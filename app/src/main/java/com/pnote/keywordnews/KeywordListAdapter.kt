package com.pnote.keywordnews

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

class KeywordListAdapter(val context: Context, val items : ArrayList<wordClass>) : RecyclerView.Adapter<KeywordListAdapter.KeyViewHolder>(){
    companion object{
        const val EXT_KEYWORD = "extra_keyword"
    }
    class KeyViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val textView = view.findViewById<TextView>(R.id.textViewOne)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KeyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.keyword_item, parent, false)
        return KeyViewHolder(view)
    }

    override fun getItemCount(): Int {
        //println(items.size)
        return items.size
    }

    override fun onBindViewHolder(holder: KeyViewHolder, position: Int) {
        holder.textView.text = items[position].word
        holder.itemView.setOnClickListener(View.OnClickListener {
            val intent = Intent(context, KeywordActivity::class.java).apply{
                putExtra(KeywordListAdapter.EXT_KEYWORD, items[position].word)
            }
            context.startActivity(intent)
        })
    }

    fun removeItem(position: Int): String{
        val str = items[position].word
        items.removeAt(position)
        notifyItemRemoved(position)
        return str;
    }
}