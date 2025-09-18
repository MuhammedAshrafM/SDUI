package com.moashraf.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Root SDUI node for a screen. */
@Serializable
sealed class SduiNode {
    abstract val id: String?
    abstract val style: Style?
    abstract val visibility: VisibilityCondition?
}

@Serializable
@SerialName("Screen")
data class ScreenNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val title: String? = null,
    val content: SduiNode
) : SduiNode()

@Serializable
@SerialName("Column")
data class ColumnNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val children: List<SduiNode> = emptyList(),
    val arrangement: MainAxisArrangement? = null,
    val alignment: CrossAxisAlignment? = null
) : SduiNode()

@Serializable
@SerialName("Row")
data class RowNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val children: List<SduiNode> = emptyList(),
    val arrangement: MainAxisArrangement? = null,
    val alignment: CrossAxisAlignment? = null
) : SduiNode()

@Serializable
@SerialName("Box")
data class BoxNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val children: List<SduiNode> = emptyList(),
    val alignment: BoxAlignment? = null
) : SduiNode()

@Serializable
@SerialName("LazyColumn")
data class LazyColumnNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val items: List<SduiNode> = emptyList(),
    val itemSpacingDp: Int? = null
) : SduiNode()

@Serializable
@SerialName("Grid")
data class GridNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val columns: Int = 2,
    val children: List<SduiNode> = emptyList(),
    val itemSpacingDp: Int? = null
) : SduiNode()

@Serializable
@SerialName("Text")
data class TextNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val text: String,
    val maxLines: Int? = null
) : SduiNode()

@Serializable
@SerialName("Image")
data class ImageNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val url: String? = null,
    val resourceName: String? = null,
    val contentScale: ContentScaleOption? = null
) : SduiNode()

@Serializable
@SerialName("Button")
data class ButtonNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val text: String,
    val action: Action? = null,
    val enabled: Boolean? = true
) : SduiNode()

@Serializable
@SerialName("Input")
data class InputNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val label: String? = null,
    val placeholder: String? = null,
    val initialValue: String? = null,
    val keyboard: KeyboardTypeOption? = null,
    val validations: List<ValidationRule> = emptyList()
) : SduiNode()

@Serializable
@SerialName("Conditional")
data class ConditionalNode(
    override val id: String? = null,
    override val style: Style? = null,
    override val visibility: VisibilityCondition? = null,
    val predicate: VisibilityCondition,
    val then: SduiNode,
    val otherwise: SduiNode? = null
) : SduiNode()

@Serializable
sealed class Action { abstract val type: String }

@Serializable @SerialName("log")
data class LogAction(val message: String, override val type: String = "log") : Action()

@Serializable @SerialName("navigate")
data class NavigateAction(val route: String, override val type: String = "navigate") : Action()

@Serializable @SerialName("submit")
data class SubmitAction(val endpoint: String, val method: String = "POST", override val type: String = "submit") : Action()

@Serializable
enum class ContentScaleOption { FillWidth, Fit, Crop, Inside, FillBounds }

@Serializable
enum class KeyboardTypeOption { Text, Email, Number, Password }

@Serializable
data class Style(
    val padding: Int? = null,
    val margin: Int? = null,
    val backgroundColor: String? = null,
    val textColor: String? = null,
    val fontSizeSp: Float? = null,
    val textAlign: String? = null,
    val widthDp: Int? = null,
    val heightDp: Int? = null,
    val cornerRadiusDp: Int? = null
)

@Serializable
data class VisibilityCondition(
    val equals: Map<String, String>? = null,
    val notEmpty: String? = null
)

@Serializable
data class ValidationRule(
    val required: Boolean? = null,
    val minLength: Int? = null,
    val pattern: String? = null,
    val errorMessage: String? = null
)

/** Transport envelope for screen definitions. */
@Serializable
data class SduiEnvelope(
    val screenId: String,
    val version: Int,
    val node: SduiNode
) 