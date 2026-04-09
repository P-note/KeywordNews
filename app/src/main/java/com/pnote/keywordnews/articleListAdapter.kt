package com.pnote.keywordnews

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class articleListAdapter(val context: Context, val newsList : NewsList) : RecyclerView.Adapter<articleListAdapter.MyViewHolder>(){
    companion object{
        const val EXT_URL = "extra_url"
    }

    class MyViewHolder(view:View) : RecyclerView.ViewHolder(view){
        val textTitle = view.findViewById<TextView>(R.id.textViewTitle)
        val imageView = view.findViewById<ImageView>(R.id.imageView)
        val textDesc = view.findViewById<TextView>(R.id.textViewDesc)
        val textDate = view.findViewById<TextView>(R.id.textViewDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.article_item, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        //println("total # of articles from api: " + newsList.totalResults)
        return newsList.articles.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val title = newsList.articles[position].title
        val imgURL = newsList.articles[position].urlToImage
        val URL = newsList.articles[position].url
        val defaultImg = R.drawable.ic_launcher_foreground
        holder.textTitle.text = title
        holder.textDesc.text = newsList.articles[position].description
        holder.textDate.text = newsList.articles[position].publishedAt
        Glide.with(context).load(newsList.articles[position].urlToImage).placeholder(defaultImg)
            .error(defaultImg).fallback(defaultImg).centerCrop().into(holder.imageView)

        holder.itemView.setOnClickListener(View.OnClickListener {
            val intent = Intent(context, webViewActivity::class.java).apply{
                putExtra(EXT_URL, URL)
            }
            context.startActivity(intent)
        })
    }
}