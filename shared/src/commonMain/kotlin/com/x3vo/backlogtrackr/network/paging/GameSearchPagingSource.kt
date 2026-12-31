package com.x3vo.backlogtrackr.network.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.x3vo.backlogtrackr.network.BacklogAPIRepository
import com.x3vo.backlogtrackr.network.igdb_model.Game
import com.x3vo.backlogtrackr.network.utils.Resource

class GameSearchPagingSource (
    val apiRepository: BacklogAPIRepository,
    val query: String,
) : PagingSource<Int, Game>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Game> {

        val offset = params.key ?: 0
        val limit = params.loadSize
        val response = apiRepository.gameSearchByName(query, limit, offset)

        return when (response) {
            is Resource.Success -> {

                val nextKey = if(response.data.size < limit) {
                    null
                } else {
                    offset + response.data.size
                }

                LoadResult.Page(
                    data = response.data,
                    prevKey = null,
                    nextKey = nextKey
                )
            }
            is Resource.Error -> {
                LoadResult.Error(Exception(response.message))
            }
            else -> {
                LoadResult.Error(IllegalStateException("Unexpected State"))
            }
        }
    }
    override fun getRefreshKey(state: PagingState<Int, Game>): Int? {
        return null
    }
}