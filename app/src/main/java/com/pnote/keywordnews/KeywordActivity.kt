package com.pnote.keywordnews

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import java.io.IOException

class KeywordActivity : AppCompatActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keyword)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val toolBar = findViewById<MaterialToolbar>(R.id.materialToolbar)
        val word = intent.getStringExtra(KeywordListAdapter.EXT_KEYWORD)
        toolBar.title = word
        val apiKey = ""
        val URL = "https://newsapi.org/v2/everything" + "?q=" + word + "&pageSize=100"+ apiKey
        println(URL)
        val client = OkHttpClient()
        val req = Request.Builder().url(URL!!).build()
        client.newCall(req).enqueue(object: Callback {
            override fun onFailure(call: Call, e: IOException) {
                Toast.makeText(this@KeywordActivity, "Request failed! please try later",Toast.LENGTH_SHORT)
                e.printStackTrace()
            }

            override fun onResponse(call: Call, response: Response) {
                response.use{
                    if(!response.isSuccessful) throw IOException("Response failed $response")
                    val responseString = response.body!!.string()
                    val dataList = Gson().fromJson(responseString, NewsList::class.java)
                    val adapter = articleListAdapter(this@KeywordActivity, dataList)
                    CoroutineScope(Dispatchers.Main).launch{
                        recyclerView.layoutManager= LinearLayoutManager(this@KeywordActivity)
                        recyclerView.adapter= adapter
                    }
                }
            }


        })
    }
}