package com.wrisknuk.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Один адаптер для дока (крупные плитки) и сетки всех приложений.
 * Растянутая плитка (8%), контрастная рамка и запуск по ОК — здесь.
 */
class AppAdapter(
    private val host: HomeActivity,
    private val layoutRes: Int
) : RecyclerView.Adapter<AppAdapter.VH>() {

    val items = ArrayList<AppItem>()

    fun submit(list: List<AppItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(layoutRes, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val icon: ImageView = v.findViewById(R.id.itemIcon)
        private val label: TextView = v.findViewById(R.id.itemLabel)

        init {
            v.isFocusable = true
            v.setOnFocusChangeListener { view, hasFocus ->
                val s = if (hasFocus) 1.08f else 1f
                view.animate().scaleX(s).scaleY(s).setDuration(120).start()
            }
            v.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) host.launch(items[pos])
            }
            v.setOnLongClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    host.showMenu(items[pos])
                    true
                } else false
            }
        }

        fun bind(item: AppItem) {
            icon.setImageDrawable(item.icon)
            label.text = item.label
        }
    }
}
