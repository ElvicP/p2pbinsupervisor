package com.p2pbinance.supervisor.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.p2pbinance.supervisor.data.models.P2PFilter
import com.p2pbinance.supervisor.data.models.PaymentMethods
import com.p2pbinance.supervisor.databinding.ItemSavedFilterBinding

class FilterAdapter(
    private val onApply: (P2PFilter) -> Unit,
    private val onDelete: (P2PFilter) -> Unit
) : ListAdapter<P2PFilter, FilterAdapter.FilterViewHolder>(FilterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilterViewHolder {
        val binding = ItemSavedFilterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FilterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FilterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FilterViewHolder(
        private val binding: ItemSavedFilterBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(filter: P2PFilter) {
            binding.filterNameText.text = filter.name

            val details = buildString {
                append(filter.tradeType.displayName)

                if (filter.minAmount != null || filter.maxAmount != null) {
                    append(" • ")
                    when {
                        filter.minAmount != null && filter.maxAmount != null ->
                            append("${filter.minAmount} - ${filter.maxAmount} VES")
                        filter.minAmount != null -> append("≥ ${filter.minAmount} VES")
                        filter.maxAmount != null -> append("≤ ${filter.maxAmount} VES")
                    }
                }

                if (filter.paymentMethods.isNotEmpty()) {
                    append(" • ")
                    val methodNames = filter.paymentMethods.take(2).map {
                        PaymentMethods.getDisplayName(it)
                    }
                    append(methodNames.joinToString(", "))
                    if (filter.paymentMethods.size > 2) {
                        append(" +${filter.paymentMethods.size - 2}")
                    }
                }
            }

            binding.filterDetailsText.text = details

            binding.applyFilterButton.setOnClickListener {
                onApply(filter)
            }

            binding.deleteFilterButton.setOnClickListener {
                onDelete(filter)
            }
        }
    }

    private class FilterDiffCallback : DiffUtil.ItemCallback<P2PFilter>() {
        override fun areItemsTheSame(oldItem: P2PFilter, newItem: P2PFilter): Boolean {
            return oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: P2PFilter, newItem: P2PFilter): Boolean {
            return oldItem == newItem
        }
    }
}
