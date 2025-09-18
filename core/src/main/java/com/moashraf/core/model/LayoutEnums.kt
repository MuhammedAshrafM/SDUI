package com.moashraf.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class MainAxisArrangement { Start, Center, End, SpaceBetween, SpaceAround, SpaceEvenly }

@Serializable
enum class CrossAxisAlignment { Start, Center, End }

@Serializable
enum class BoxAlignment { TopStart, TopCenter, TopEnd, CenterStart, Center, CenterEnd, BottomStart, BottomCenter, BottomEnd } 