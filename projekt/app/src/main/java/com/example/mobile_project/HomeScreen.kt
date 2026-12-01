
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_project.data.RetrofitClient
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
@Composable
fun HomeScreen() {
    var loadError by remember { mutableStateOf<String?>(null) }
    var items by remember { mutableStateOf(arrayListOf<Event>()) }
    LaunchedEffect(Unit) {
        try {
            loadError = null

            val response = withContext(Dispatchers.IO) {
                RetrofitClient.eventApi.getEvents()
            }

            items = ArrayList(response.data.map { strapiEvent ->
                Event(
                    title = strapiEvent.title,
                    date = formatStrapiDate(strapiEvent.startDateTime,
                        "dd.MM.yyyy"
                    ),
                    time = formatStrapiDate(
                        strapiEvent.startDateTime,
                        "HH:mm"
                    ) + " - " + formatStrapiDate(
                        strapiEvent.endDateTime,
                        "HH:mm"
                    ),
                    location = strapiEvent.location
                )
            })

            android.util.Log.d("STRAPI", "Events loaded: ${items.size}")

        } catch (e: Exception) {
            loadError = e.message ?: "Unknown error"
            android.util.Log.e("STRAPI", "Failed to load events", e)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Text(
            text = loadError ?: "Events loaded: ${items.size}",
            modifier = Modifier.padding(16.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(20.dp),
            factory = { context ->
                LayoutInflater.from(context)
                    .inflate(R.layout.list_item, null)
                    .apply {
                        findViewById<TextView>(R.id.list_item_text).apply {
                            text = items.firstOrNull()?.title ?: ""
                            textSize = 26f
                        }
                    }
            },
            update = { view ->
                view.findViewById<TextView>(R.id.list_item_text).text =
                    items.firstOrNull()?.title ?: ""
            }
        )

        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "OGŁOSZENIA I AKTUALNOŚCI",
            modifier = Modifier.padding(16.dp)
        )

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            factory = { context ->
                RecyclerView(context).apply {
                    layoutManager = LinearLayoutManager(
                        context,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )
                    adapter = EventAdapter(context, items)
                    clipToPadding = false
                    clipChildren = false
                    setPadding(0, 0, 40, 0)
                }
            },
            update = { recyclerView ->
                (recyclerView.adapter as? EventAdapter)?.submitEvents(items)
            }
        )
    }
}

class EventAdapter(
    var context: Context,
    var arrayList: ArrayList<Event>
) : RecyclerView.Adapter<EventAdapter.ViewHolder>() {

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
        holder.dateView.text = "${event.date} | ${event.time}"
        holder.locationView.text = event.location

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

    fun submitEvents(newEvents: List<Event>) {
        arrayList.clear()
        arrayList.addAll(newEvents)
        notifyDataSetChanged()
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
fun formatStrapiDate(dateString: String, pattern: String): String {
    val inputFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        Locale.getDefault()
    ).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    val outputFormat = SimpleDateFormat(
        pattern,
        Locale.getDefault()
    ).apply {
        timeZone = TimeZone.getDefault()
    }

    return try {
        val date: Date = inputFormat.parse(dateString)!!
        outputFormat.format(date)
    } catch (e: Exception) {
        dateString
    }
}