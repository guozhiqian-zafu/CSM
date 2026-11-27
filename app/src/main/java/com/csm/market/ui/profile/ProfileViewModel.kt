package com.csm.market.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.csm.market.CsmApp
import com.csm.market.data.repo.FavoriteRepository
import com.csm.market.data.repo.MessageRepository
import com.csm.market.data.repo.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 「我的」页顶部的三个数字：在售、收藏、未读。
 *
 * 这里不引入新的接口，直接用已有仓库汇总：数字错了最多是显示不准，
 * 不值得为它再加一个统计 API；任何一个请求失败就退化成 0，不影响页面可用。
 */
class ProfileViewModel(
    private val products: ProductRepository,
    private val favorites: FavoriteRepository,
    private val messages: MessageRepository
) : ViewModel() {

    data class Stats(
        val listings: Int = 0,
        val favorites: Int = 0,
        val unread: Int = 0
    )

    private val _stats = MutableStateFlow(Stats())
    val stats: StateFlow<Stats> = _stats.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _stats.value = Stats(
                listings = safe({ products.myListings().size }, 0),
                favorites = safe({ favorites.countFavorites() }, 0),
                unread = safe({ messages.unreadCount() }, 0)
            )
        }
    }

    private suspend fun <T> safe(block: suspend () -> T, fallback: T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        fallback
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container =
                    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CsmApp).container
                ProfileViewModel(
                    container.productRepository,
                    container.favoriteRepository,
                    container.messageRepository
                )
            }
        }
    }
}