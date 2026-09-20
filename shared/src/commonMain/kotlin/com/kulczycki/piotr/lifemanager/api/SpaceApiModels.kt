package com.kulczycki.piotr.lifemanager.api

import com.kulczycki.piotr.lifemanager.domainModels.Space
import kotlinx.serialization.Serializable

@Serializable
data class SpaceInput(
    val name: String,
)

@Serializable
data class SpaceResponse(val space: Space)

@Serializable
data class SpaceListResponse(val spaces: List<Space>)
