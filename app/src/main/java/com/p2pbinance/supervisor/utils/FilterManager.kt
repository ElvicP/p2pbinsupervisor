package com.p2pbinance.supervisor.utils

import android.content.Context
import android.content.SharedPreferences
import com.p2pbinance.supervisor.data.models.P2PFilter

class FilterManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("filters_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_SAVED_FILTERS = "saved_filters"
        private const val KEY_ACTIVE_FILTER = "active_filter"
    }

    fun saveFilters(filters: List<P2PFilter>) {
        val json = P2PFilter.listToJson(filters)
        prefs.edit().putString(KEY_SAVED_FILTERS, json).apply()
    }

    fun getSavedFilters(): List<P2PFilter> {
        val json = prefs.getString(KEY_SAVED_FILTERS, null) ?: return emptyList()
        return try {
            P2PFilter.listFromJson(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addFilter(filter: P2PFilter) {
        val currentFilters = getSavedFilters().toMutableList()

        // Remove existing filter with same name
        currentFilters.removeAll { it.name == filter.name }

        // Add new filter
        currentFilters.add(filter)

        saveFilters(currentFilters)
    }

    fun removeFilter(filterName: String) {
        val currentFilters = getSavedFilters().toMutableList()
        currentFilters.removeAll { it.name == filterName }
        saveFilters(currentFilters)
    }

    fun setActiveFilter(filterName: String?) {
        prefs.edit().putString(KEY_ACTIVE_FILTER, filterName).apply()
    }

    fun getActiveFilter(): P2PFilter? {
        val filterName = prefs.getString(KEY_ACTIVE_FILTER, null) ?: return null
        return getSavedFilters().find { it.name == filterName }
    }

    fun getActiveFilterName(): String? {
        return prefs.getString(KEY_ACTIVE_FILTER, null)
    }

    fun updateFilter(filterName: String, updatedFilter: P2PFilter) {
        val currentFilters = getSavedFilters().toMutableList()
        val index = currentFilters.indexOfFirst { it.name == filterName }

        if (index != -1) {
            currentFilters[index] = updatedFilter
            saveFilters(currentFilters)

            // Update active filter if it was the one being updated
            if (getActiveFilterName() == filterName) {
                setActiveFilter(updatedFilter.name)
            }
        }
    }

    fun clearAllFilters() {
        prefs.edit().remove(KEY_SAVED_FILTERS).apply()
        prefs.edit().remove(KEY_ACTIVE_FILTER).apply()
    }
}
