package com.example.insertcode_grupojm.data.remote

import com.example.insertcode_grupojm.model.Post
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// API REST de práctica (JSONPlaceholder), conservada de la evaluación anterior.
interface ApiService {

    @GET("posts")
    suspend fun getPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun getPostById(@Path("id") id: Int): Post

    @GET("posts")
    suspend fun getPostsByUser(@Query("userId") userId: Int): List<Post>

    @POST("posts")
    suspend fun createPost(@Body newPost: Post): Post
}
