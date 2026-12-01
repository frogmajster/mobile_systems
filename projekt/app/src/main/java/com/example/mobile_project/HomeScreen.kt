
package com.example.mobile_project

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.marginEnd
import androidx.core.view.marginStart
import androidx.core.view.marginTop
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

@Composable

fun HomeScreen() {

    val items = populateCarousel()
    Column(modifier= Modifier.fillMaxSize()) {
        Text(   text="Home Screen", Modifier.padding(16.dp))
        Spacer(modifier = Modifier.height(30.dp))
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(250.dp).padding(20.dp),
            factory = { context ->
                LayoutInflater.from(context)
                    .inflate(R.layout.list_item, null)
                    .apply {
                        findViewById<TextView>(R.id.list_item_text).apply {
                            text = items[0].title
                            textSize = 26f
                        }
                    }
            }

        )
        Spacer(modifier = Modifier.height(80.dp))
        Text(text="OGŁOSZENIA I AKTUALNOŚCI", Modifier.padding(16.dp) )

        AndroidView(modifier = Modifier.fillMaxWidth().height(180.dp),
            factory = { context -> RecyclerView(context).apply {
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = ImageAdapter(context, items
                )
                clipToPadding = false
                clipChildren = false
                setPadding(0, 0, 40, 0)
                adapter = ImageAdapter(context, items)
            }

            }
        )
    }

}
fun populateCarousel(): ArrayList<Event> {

    val items = arrayListOf<Event>()

    items.add(
        Event(
            "Prezentacja: jak zrobić gre i się nie narobić",
            "03.12.2026",
            "17:00 - 19:00",
            "Sala kinowa, budynek B19"
        )
    )
    items.add(
        Event(
            "DNS Game jam 4 już dziś",
            "05.12.2026",
            "10:00 - 20:00",
            "Zatoka Sportu "
        )
    )
    items.add(
        Event(
            "Spotkanie cowork",
            "03.11.2026",
            "16:00 - 18:00",
            "210/211, budynek B19"
        )
    )

    return items
}

class ImageAdapter(
    var context: Context,
    var arrayList: ArrayList<Event>
) : RecyclerView.Adapter<ImageAdapter.ViewHolder>() {

    var onItemClickListener: OnItemClickListener? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val event = arrayList[position]

        holder.textView.text = event.title

        holder.dateView.text =
            "${event.date} | ${event.time}"

        holder.locationView.text =
            event.location

        holder.itemView.setOnClickListener {
            onItemClickListener?.onClick(
                holder.textView,
                event.title
            )
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val textView: TextView =
            itemView.findViewById(R.id.list_item_text)

        val dateView: TextView =
            itemView.findViewById(R.id.event_date)

        val locationView: TextView =
            itemView.findViewById(R.id.event_location)
    }

    interface OnItemClickListener {
        fun onClick(textView: TextView, path: String?)
    }
}

data class Event(
    val title: String,
    val date: String,
    val time: String,
    val location: String
)
