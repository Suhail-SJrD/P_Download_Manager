package com.example.smartdownload.viewmodel

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartdownload.network.Post
import com.example.smartdownload.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PostUiState(
    val isLoading: Boolean = false,
    val data: List<Post> = emptyList(),
    val error: String = ""
)

class PostViewModel : ViewModel() {


    private val _uiState = MutableStateFlow(PostUiState());

    val uiState: StateFlow<PostUiState> = _uiState;


    init {
        fetchPosts()
    }

    fun fetchPosts() {


        viewModelScope.launch {
            _uiState.value = PostUiState(isLoading = true);

            try {
                val response = RetrofitClient.api.getPosts();
                _uiState.value = PostUiState(isLoading = false, data = response)

            } catch (e: Exception) {
                _uiState.value = PostUiState(
                    isLoading = false,
                    error = e.message ?: "Something went wrong"
                )
            }

        }


    }


}