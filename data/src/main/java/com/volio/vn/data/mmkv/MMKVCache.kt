package com.volio.vn.data.mmkv

import com.tencent.mmkv.MMKV
import com.volio.vn.data.models.DummyCategoryModel
import com.volio.vn.data.models.DummyModel

object MMKVCache {
    private const val KEY_CACHE_DUMMY_CATEGORY = "KEY_CACHE_DUMMY_CATEGORY"
    private const val KEY_CACHE_DUMMY_MODEL = "KEY_CACHE_DUMMY_MODEL"


    @Synchronized
    fun setListDummyCategory(listCategory: List<DummyCategoryModel>) {
        MMKV.defaultMMKV().encodeListParcelable(KEY_CACHE_DUMMY_CATEGORY, listCategory)
    }

    fun getAlDummyCategory(): List<DummyCategoryModel> {
        return MMKV.defaultMMKV().decodeListParcelable(KEY_CACHE_DUMMY_CATEGORY, listOf())
            ?: listOf()
    }

    @Synchronized
    fun setListDummyModel(listCategory: List<DummyModel>) {
        val dataSave = updateData(listCategory, getAllDummyModel())
        MMKV.defaultMMKV().encodeListParcelable(KEY_CACHE_DUMMY_MODEL, dataSave)
    }

    fun getAllDummyModel(): List<DummyModel> {
        return MMKV.defaultMMKV().decodeListParcelable(KEY_CACHE_DUMMY_MODEL, listOf())
            ?: listOf()
    }


    private fun <T> updateData(listUpdate: List<T>, dataAll: List<T>): List<T> {
        val listNew: MutableList<T> = mutableListOf()
        val listSave: MutableList<T> = mutableListOf()

        listSave.addAll(listUpdate)

        fun getItemUpdate(data: T): T {
            listUpdate.forEach {
                if ((it is DummyModel && data is DummyModel)) {
                    if (it.id == data.id) {
                        listSave.remove(it)
                        return it
                    }
                }
            }
            return data
        }

        dataAll.forEach {
            listNew.add(getItemUpdate(it))
        }

        return listNew + listSave
    }


}