package com.pnote.keywordnews

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import java.io.IOException

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [TopHeadlineFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class TopHeadlineFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    private var alive : Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_top_headline, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)

        val client = OkHttpClient()
        val baseURL = "https://newsapi.org"
        val apiKey = ""
        val plusAlpha = "/v2/top-headlines?country=us&apiKey=" + apiKey
        val req = Request.Builder().url(baseURL + plusAlpha).build()
        client.newCall(req).enqueue(object: Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
            }

            override fun onResponse(call: Call, response: Response) {
                response.use{
                    if(alive){
                        if(!response.isSuccessful) throw IOException("Response failed $response")
                        val responseString = response.body!!.string()
                        val dataList = Gson().fromJson(responseString, NewsList::class.java)
                        val adapter = articleListAdapter(activity as Context, dataList)
                        CoroutineScope(Dispatchers.Main).launch{
                            recyclerView.layoutManager= LinearLayoutManager(activity)
                            recyclerView.adapter= adapter
                        }
                    }
                }
            }


        })

        return view
    }

    override fun onResume() {
        super.onResume()
        alive = true
    }

    override fun onPause() {
        super.onPause()
        alive = false
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment TopHeadlineFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            TopHeadlineFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}