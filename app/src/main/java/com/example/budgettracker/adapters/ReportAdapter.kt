package com.example.budgettracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettracker.R

class ReportAdapter(
    private var items: List<Pair<String, Double>>
) : RecyclerView.Adapter<ReportAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
        val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (categoryName, total) = items[position]
        holder.tvCategoryName.text = categoryName
        holder.tvTotal.text = String.format("R %.2f", total)
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Pair<String, Double>>) {
        items = newItems
        notifyDataSetChanged()
    }
}