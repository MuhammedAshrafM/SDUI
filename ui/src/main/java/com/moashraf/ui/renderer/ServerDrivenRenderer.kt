package com.moashraf.ui.renderer

import android.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.moashraf.core.model.*
import kotlin.collections.all
import kotlin.collections.chunked
import kotlin.collections.forEach
import kotlin.collections.set
import kotlin.let
import kotlin.takeIf
import kotlin.text.isEmpty
import kotlin.text.isNullOrEmpty
import kotlin.text.orEmpty

/** Remembers UI state by node id, used for inputs and conditional rendering. */
@Composable
fun rememberSduiState(): MutableMap<String, String> = remember { mutableStateMapOf() }

/**
 * Render a [SduiNode] tree.
 */
@Composable
fun ServerDrivenRenderer(node: SduiNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    if (!isVisible(node, state)) return
    when (node) {
        is ScreenNode -> ServerDrivenRenderer(node.content, state, onAction, modifier)
        is ColumnNode -> RenderColumn(node, state, onAction, modifier)
        is RowNode -> RenderRow(node, state, onAction, modifier)
        is BoxNode -> RenderBox(node, state, onAction, modifier)
        is LazyColumnNode -> RenderLazyColumn(node, state, onAction, modifier)
        is GridNode -> RenderGrid(node, state, onAction, modifier)
        is TextNode -> RenderText(node, modifier)
        is ImageNode -> RenderImage(node, modifier)
        is ButtonNode -> RenderButton(node, onAction, modifier)
        is InputNode -> RenderInput(node, state, modifier)
        is ConditionalNode -> {
            val branch = if (isConditionMet(node.predicate, state)) node.then else node.otherwise
            if (branch != null) ServerDrivenRenderer(branch, state, onAction, modifier)
        }
    }
}

private fun isVisible(node: SduiNode, state: Map<String, String>): Boolean {
    val cond = node.visibility ?: return true
    return isConditionMet(cond, state)
}

private fun isConditionMet(cond: VisibilityCondition, state: Map<String, String>): Boolean {
    cond.equals?.forEach { (key, expected) ->
        if (state[key] != expected) return false
    }
    cond.notEmpty?.let { key -> if (state[key].isNullOrEmpty()) return false }
    return true
}

@Composable
private fun RenderColumn(node: ColumnNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, base: Modifier) {
    val m = base.then(node.style.toBackground()).then(node.style.toPadding()).fillMaxWidth()
    Column(
        modifier = m,
        verticalArrangement = node.arrangement.toVerticalArrangement(),
        horizontalAlignment = node.alignment.toHorizontalAlignment()
    ) {
        node.children.forEach { child -> ServerDrivenRenderer(child, state, onAction) }
    }
}

@Composable
private fun RenderRow(node: RowNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, base: Modifier) {
    val m = base.then(node.style.toBackground()).then(node.style.toPadding()).fillMaxWidth()
    Row(
        modifier = m,
        verticalAlignment = node.alignment.toVerticalAlignment(),
        horizontalArrangement = node.arrangement.toHorizontalArrangement()
    ) {
        node.children.forEach { child -> ServerDrivenRenderer(child, state, onAction, Modifier.weight(1f, false)) }
    }
}

@Composable
private fun RenderBox(node: BoxNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, base: Modifier) {
    val m = base.then(node.style.toBackground()).then(node.style.toPadding()).fillMaxWidth()
    Box(modifier = m, contentAlignment = node.alignment.toBoxAlignment()) {
        node.children.forEach { child -> ServerDrivenRenderer(child, state, onAction) }
    }
}

@Composable
private fun RenderLazyColumn(node: LazyColumnNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, base: Modifier) {
    val m = base.then(node.style.toBackground()).then(node.style.toPadding()).fillMaxSize()
    val spacing = (node.itemSpacingDp ?: 0).dp
    LazyColumn(modifier = m, verticalArrangement = Arrangement.spacedBy(spacing)) {
        items(node.items, key = { it.id ?: it.hashCode().toString() }) { item ->
            ServerDrivenRenderer(item, state, onAction, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun RenderGrid(node: GridNode, state: MutableMap<String, String>, onAction: (Action) -> Unit, base: Modifier) {
    // Simple row-based grid for POC. For production, use LazyVerticalGrid from foundation.
    val rows = node.children.chunked(node.columns)
    val spacing = (node.itemSpacingDp ?: 8).dp
    Column(base.then(node.style.toPadding()).then(node.style.toBackground())) {
        rows.forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                rowItems.forEach { item ->
                    Box(Modifier.weight(1f)) { ServerDrivenRenderer(item, state, onAction, Modifier.fillMaxWidth()) }
                }
            }
            Spacer(Modifier.height(spacing))
        }
    }
}

@Composable
private fun RenderText(node: TextNode, base: Modifier) {
    val style = node.style
    val modifier = base.then(style.toPadding())
    Text(
        text = node.text,
        color = style.textColorOr(MaterialTheme.colorScheme.onBackground),
//        style = TextStyle(fontSize = style.fontSizeSp?.sp ?: 16.sp,
//            textAlign = style.textAlignOr(null)),
        maxLines = node.maxLines ?: Int.MAX_VALUE,
        modifier = modifier
    )
}

@Composable
private fun RenderImage(node: ImageNode, base: Modifier) {
    val style = node.style
    val modifier = base.then(style.toPadding())
    val cs = node.contentScale.toCompose()
    when {
        node.url != null -> AsyncImage(model = node.url, contentDescription = null, contentScale = cs, modifier = modifier)
        node.resourceName != null -> {
            val context = LocalContext.current
            val resId = remember(node.resourceName) {
                context.resources.getIdentifier(node.resourceName, "drawable", context.packageName).takeIf { it != 0 }
                    ?: R.drawable.sym_def_app_icon
            }
            Image(painter = painterResource(id = resId), contentDescription = null, contentScale = cs, modifier = modifier)
        }
    }
}

@Composable
private fun RenderButton(node: ButtonNode, onAction: (Action) -> Unit, base: Modifier) {
    val style = node.style
    val modifier = base.then(style.toPadding())
    Button(onClick = { node.action?.let(onAction) }, enabled = node.enabled ?: true, modifier = modifier) {
        Text(node.text)
    }
}

@Composable
private fun RenderInput(node: InputNode, state: MutableMap<String, String>, base: Modifier) {
    val id = node.id ?: return
    var text by remember(id) { mutableStateOf(node.initialValue.orEmpty()) }
    LaunchedEffect(text) {
        state[id] = text
    }
    val modifier = base.then(node.style.toPadding()).fillMaxWidth()
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = node.label?.let { { Text(it) } },
        placeholder = node.placeholder?.let { { Text(it) } },
        isError = !node.validations.all { it.validate(text) },
        modifier = modifier
    )
}

// ---------------- helpers ----------------

private fun ValidationRule.validate(text: String): Boolean {
    if (required == true && text.isEmpty()) return false
    if (minLength != null && text.length < (minLength ?: 0)) return false
    if (!pattern.isNullOrEmpty() && !(kotlin.text.Regex(pattern ?: "").matches(text))) return false
    return true
}

private fun Style?.toPadding(): Modifier = this?.padding?.let {
    Modifier.padding(it.dp)
} ?: Modifier
private fun Style?.toBackground(): Modifier = this?.backgroundColor?.let { hex ->
    parseColor(hex)?.let { Modifier.background(it) } ?: Modifier
} ?: Modifier

private fun Style?.textColorOr(fallback: Color): Color = this?.textColor?.let { parseColor(it) } ?: fallback
private fun Style?.textAlignOr(fallback: TextAlign?): TextAlign? = when (this?.textAlign) {
    "Start" -> TextAlign.Start
    "Center" -> TextAlign.Center
    "End" -> TextAlign.End
    else -> fallback
}

private fun parseColor(hex: String): Color? = runCatching {
    Color(
        android.graphics.Color.parseColor(
            hex
        )
    )
}.getOrNull()

private fun MainAxisArrangement?.toVerticalArrangement(): Arrangement.Vertical = when (this) {
    MainAxisArrangement.Start -> Arrangement.Top
    MainAxisArrangement.Center -> Arrangement.Center
    MainAxisArrangement.End -> Arrangement.Bottom
    MainAxisArrangement.SpaceBetween -> Arrangement.SpaceBetween
    MainAxisArrangement.SpaceAround -> Arrangement.SpaceAround
    MainAxisArrangement.SpaceEvenly -> Arrangement.SpaceEvenly
    null -> Arrangement.Top
}

private fun MainAxisArrangement?.toHorizontalArrangement(): Arrangement.Horizontal = when (this) {
    MainAxisArrangement.Start -> Arrangement.Start
    MainAxisArrangement.Center -> Arrangement.Center
    MainAxisArrangement.End -> Arrangement.End
    MainAxisArrangement.SpaceBetween -> Arrangement.SpaceBetween
    MainAxisArrangement.SpaceAround -> Arrangement.SpaceAround
    MainAxisArrangement.SpaceEvenly -> Arrangement.SpaceEvenly
    null -> Arrangement.Start
}

private fun CrossAxisAlignment?.toHorizontalAlignment(): Alignment.Horizontal = when (this) {
    CrossAxisAlignment.Start -> Alignment.Start
    CrossAxisAlignment.Center -> Alignment.CenterHorizontally
    CrossAxisAlignment.End -> Alignment.End
    null -> Alignment.Start
}

private fun CrossAxisAlignment?.toVerticalAlignment(): Alignment.Vertical = when (this) {
    CrossAxisAlignment.Start -> Alignment.Top
    CrossAxisAlignment.Center -> Alignment.CenterVertically
    CrossAxisAlignment.End -> Alignment.Bottom
    null -> Alignment.CenterVertically
}

private fun BoxAlignment?.toBoxAlignment(): Alignment = when (this) {
    BoxAlignment.TopStart -> Alignment.TopStart
    BoxAlignment.TopCenter -> Alignment.TopCenter
    BoxAlignment.TopEnd -> Alignment.TopEnd
    BoxAlignment.CenterStart -> Alignment.CenterStart
    BoxAlignment.Center -> Alignment.Center
    BoxAlignment.CenterEnd -> Alignment.CenterEnd
    BoxAlignment.BottomStart -> Alignment.BottomStart
    BoxAlignment.BottomCenter -> Alignment.BottomCenter
    BoxAlignment.BottomEnd -> Alignment.BottomEnd
    null -> Alignment.TopStart
}

private fun ContentScaleOption?.toCompose(): ContentScale = when (this) {
    ContentScaleOption.FillWidth -> ContentScale.FillWidth
    ContentScaleOption.Fit -> ContentScale.Fit
    ContentScaleOption.Crop -> ContentScale.Crop
    ContentScaleOption.Inside -> ContentScale.Inside
    ContentScaleOption.FillBounds -> ContentScale.FillBounds
    null -> ContentScale.Fit
} 