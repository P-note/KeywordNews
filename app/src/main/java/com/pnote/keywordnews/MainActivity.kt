package com.pnote.keywordnews

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val bottomNavigationbar = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        supportFragmentManager.beginTransaction().add(R.id.main_frameLayout, TopHeadlineFragment()).commit()
        bottomNavigationbar.setOnItemSelectedListener {
            when(it.itemId){
                R.id.menu_TopHeadline -> {
                    fragTransition(TopHeadlineFragment())
                    true
                }
                R.id.menu_Search -> {
                    fragTransition(SearchFragment())
                    true
                }
                R.id.menu_Keyword -> {
                    fragTransition(KeywordFragment())
                    true
                }
                else -> false
            }
        }

    }

    fun fragTransition(fragment: Fragment){
        supportFragmentManager.beginTransaction().replace(R.id.main_frameLayout, fragment).commit()
    }

}