package com.volio.vn.data.service.api

import com.volio.vn.data.Constants.CATEGORIES
import com.volio.vn.data.Constants.ITEMS
import com.volio.vn.data.entities.remote.BaseResponse
import com.volio.vn.data.entities.remote.dummy.DummyCategoryRemoteEntity
import com.volio.vn.data.entities.remote.dummy.DummyRemoteEntity
import retrofit2.http.GET
import retrofit2.http.Query

interface SampleApi {

    @GET(ITEMS)
    suspend fun getDummyByIdDummyCategory(
        @Query("category_id") category: String,
        @Query("offset") offset: Int,
        @Query("limit") size: Int
    ): BaseResponse<DummyRemoteEntity>

    @GET(CATEGORIES)
    suspend fun getAllDummyCategory(
        @Query("parent_id") category: String,
    ): BaseResponse<DummyCategoryRemoteEntity>
}
