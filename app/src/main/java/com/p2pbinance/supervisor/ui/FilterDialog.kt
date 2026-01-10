package com.p2pbinance.supervisor.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.chip.Chip
import com.p2pbinance.supervisor.R
import com.p2pbinance.supervisor.data.models.P2PFilter
import com.p2pbinance.supervisor.data.models.PaymentMethods
import com.p2pbinance.supervisor.data.models.TradeType
import com.p2pbinance.supervisor.databinding.DialogFilterBinding

class FilterDialog(
    private val existingFilter: P2PFilter? = null,
    private val onSave: (P2PFilter) -> Unit
) : DialogFragment() {

    private var _binding: DialogFilterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogFilterBinding.inflate(LayoutInflater.from(context))

        setupPaymentMethodChips()
        populateExistingFilter()

        return AlertDialog.Builder(requireContext())
            .setTitle(if (existingFilter != null) "Editar Filtro" else "Crear Filtro")
            .setView(binding.root)
            .setPositiveButton("Guardar") { _, _ ->
                saveFilter()
            }
            .setNegativeButton("Cancelar", null)
            .create()
    }

    private fun setupPaymentMethodChips() {
        PaymentMethods.ALL.forEach { paymentMethod ->
            val chip = Chip(context).apply {
                text = paymentMethod.displayName
                isCheckable = true
                tag = paymentMethod.identifier
            }
            binding.paymentMethodsChipGroup.addView(chip)
        }
    }

    private fun populateExistingFilter() {
        existingFilter?.let { filter ->
            binding.filterNameInput.setText(filter.name)

            when (filter.tradeType) {
                TradeType.BUY -> binding.buyChip.isChecked = true
                TradeType.SELL -> binding.sellChip.isChecked = true
            }

            filter.minAmount?.let {
                binding.minAmountInput.setText(it.toString())
            }

            filter.maxAmount?.let {
                binding.maxAmountInput.setText(it.toString())
            }

            // Check payment method chips
            for (i in 0 until binding.paymentMethodsChipGroup.childCount) {
                val chip = binding.paymentMethodsChipGroup.getChildAt(i) as? Chip
                chip?.let {
                    if (filter.paymentMethods.contains(it.tag as String)) {
                        it.isChecked = true
                    }
                }
            }
        }
    }

    private fun saveFilter() {
        val name = binding.filterNameInput.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(context, "Por favor ingresa un nombre para el filtro", Toast.LENGTH_SHORT).show()
            return
        }

        val tradeType = if (binding.buyChip.isChecked) TradeType.BUY else TradeType.SELL

        val minAmount = binding.minAmountInput.text.toString().toDoubleOrNull()
        val maxAmount = binding.maxAmountInput.text.toString().toDoubleOrNull()

        val selectedPaymentMethods = mutableListOf<String>()
        for (i in 0 until binding.paymentMethodsChipGroup.childCount) {
            val chip = binding.paymentMethodsChipGroup.getChildAt(i) as? Chip
            if (chip?.isChecked == true) {
                selectedPaymentMethods.add(chip.tag as String)
            }
        }

        val filter = P2PFilter(
            name = name,
            tradeType = tradeType,
            paymentMethods = selectedPaymentMethods,
            minAmount = minAmount,
            maxAmount = maxAmount
        )

        onSave(filter)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
