package com.pnote.keywordnews

import android.app.Dialog
import android.content.ContentValues.TAG
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

data class wordClass(val word: String)

class KeywordFragment : Fragment() {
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_keyword, container, false)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_pencil)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val wordList = arrayListOf<wordClass>()
        val adapter = KeywordListAdapter(activity as Context, wordList)
        var newItem = ""
        recyclerView.layoutManager= LinearLayoutManager(activity)
        recyclerView.adapter = adapter
        FirebaseApp.initializeApp(activity as Context)
        val db = FirebaseFirestore.getInstance()
        db.collection("words")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val item = wordClass(document["word"] as String)
                    Log.d(TAG, "${document.id} => ${document.data}")
                    wordList.add(item)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.d(TAG, "Error getting documents: ", exception)
            }

        val mIth = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP or ItemTouchHelper.DOWN,
                ItemTouchHelper.LEFT
            ) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: ViewHolder, target: ViewHolder
                ): Boolean {
                    val fromPos = viewHolder.adapterPosition
                    val toPos = target.adapterPosition
                    // move item in `fromPos` to `toPos` in adapter.
                    return true // true if moved, false otherwise
                }

                override fun onSwiped(viewHolder: ViewHolder, direction: Int) {
                    val str = adapter.removeItem(viewHolder.layoutPosition)
                    db.collection("words").document(str)
                        .delete()
                        .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully deleted!") }
                        .addOnFailureListener { e -> Log.w(TAG, "Error deleting document", e) }
                    adapter.notifyDataSetChanged()
                }
            })
        mIth.attachToRecyclerView(recyclerView)

        fab.setOnClickListener {
            val builder = AlertDialog.Builder(activity as Context, 0)
                val view = LayoutInflater.from(context).inflate(R.layout.custom_dialog_layout, null)
                builder.setView(view)
                val btnOk = view.findViewById<Button>(R.id.okButton)
                val btnCancel = view.findViewById<Button>(R.id.cancelButton)
                val textbox = view.findViewById<EditText>(R.id.editTextInput)

                val customDialog : AlertDialog = builder.create()
                btnOk.setOnClickListener {
                    if(textbox.text.isNullOrBlank()){
                        Toast.makeText(context, "err : Blank input!", Toast.LENGTH_SHORT).show()
                    }
                    else{
                        newItem = textbox.text.toString()
                        val word = hashMapOf("word" to newItem)
                        db.collection("words").document(newItem)
                            .set(word)
                            .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully written!") }
                            .addOnFailureListener { e -> Log.w(TAG, "Error writing document", e) }
                        wordList.add(wordClass(newItem))
                        adapter.notifyDataSetChanged()
                        println(newItem)
                        customDialog.dismiss()
                    }
                }
                btnCancel.setOnClickListener{
                    customDialog.dismiss()
                }
                customDialog.show()
        }

        return view
    }



    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment KeywordFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            KeywordFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}