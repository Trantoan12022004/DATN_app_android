package com.example.do_an_tot_nghiep.repository

import com.example.do_an_tot_nghiep.container.DeleteResponse
import com.example.do_an_tot_nghiep.container.HistoryResponse
import com.example.do_an_tot_nghiep.container.MessageRequest
import com.example.do_an_tot_nghiep.container.MessageResponse
import com.example.do_an_tot_nghiep.container.SupportReq
import com.example.do_an_tot_nghiep.container.SupportRes
import com.example.do_an_tot_nghiep.container.ThreadRequest
import com.example.do_an_tot_nghiep.container.ThreadResponse
import com.example.do_an_tot_nghiep.container.ThreadsResponse

class ChatBotRepository(private val apiService: ApiService) {

    suspend fun createThread(request: ThreadRequest): ThreadResponse? {
        return try {
            val response = apiService.createThread( request)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun sendMessage(request: MessageRequest): MessageResponse? {
        return try {
            val response = apiService.sendMessage(request)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getHistory(threadId: Int, userId: Int) : HistoryResponse?{
        return try {
            val response = apiService.getHistory(threadId, userId)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteThread(threadId: Int, userId: Int): DeleteResponse? {
        return try {
            val response = apiService.deleteThread(threadId, userId)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getThreads(userId: Int): ThreadsResponse? {
        return try {
            val response = apiService.getThreads(userId)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createSupport(req : SupportReq) : SupportRes? {
        return try {
            val response = apiService.createSupport(req)
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}