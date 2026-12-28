package com.kulczycki.piotr.lifemanager.repos

import com.kulczycki.piotr.lifemanager.api.SpaceInput
import com.kulczycki.piotr.lifemanager.domainModels.Space
import com.kulczycki.piotr.lifemanager.network.SpaceClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpacesRepository(private val client: SpaceClient) {
    private val _spaces = MutableStateFlow<List<Space>>(emptyList())
    val spaces: StateFlow<List<Space>> = _spaces.asStateFlow()

    suspend fun refresh() {
        _spaces.value = client.list()
    }

    suspend fun create(input: SpaceInput): Space {
        val space = client.create(input)
        _spaces.value = _spaces.value + space
        return space
    }

    suspend fun delete(id: Int) {
        client.delete(id)
        _spaces.value = _spaces.value.filterNot { it.id == id }
    }
}
