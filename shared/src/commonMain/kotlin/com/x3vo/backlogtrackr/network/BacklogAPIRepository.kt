package com.x3vo.backlogtrackr.network

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.x3vo.backlogtrackr.network.igdb_model.Game
import com.x3vo.backlogtrackr.network.igdb_model.GameTimeToBeat
import com.x3vo.backlogtrackr.network.paging.GameSearchPagingSource
import com.x3vo.backlogtrackr.network.utils.Resource
import com.x3vo.backlogtrackr.network.utils.safeApiCall
import com.x3vo.backlogtrackr.ui.BacklogApi
import kotlinx.coroutines.flow.Flow

class BacklogAPIRepository (private val backlogApi: BacklogApi) {
    suspend fun gameSearchByName(gameName: String, limit:Int = 10, offset:Int = 0): Resource<List<Game>> {
        return safeApiCall {
            backlogApi.gameSearchByName(gameName, limit, offset ).map { it.formatCoverURL() }
        }
    }

    fun gameSearchByNamePaged(query: String): Flow<PagingData<Game>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                prefetchDistance = 3,
                enablePlaceholders = false,
                initialLoadSize = 10
            ),
            pagingSourceFactory = {
                GameSearchPagingSource(this, query)
            }
        ).flow
    }

    suspend fun gameSearchById(gameId: String): Resource<List<Game>> {
        return safeApiCall {
            backlogApi.gameSearchById(gameId).map { it.formatCoverURL() }
        }
    }

    suspend fun getTimeToBeat(gameId: String): Resource<List<GameTimeToBeat>> {
        return safeApiCall {
            backlogApi.getTimeToBeat(gameId)
        }
    }

    private fun Game.formatCoverURL(): Game {
        val rawCoverURL = this.cover?.url ?: return this
        val formattedCoverURL = if (rawCoverURL.isNotEmpty()) {
            "https:${rawCoverURL.replace("t_thumb", "t_cover_big")}"
        } else {
            ""
        }
        return this.copy(cover = this.cover.copy(url = formattedCoverURL))
    }
}
