package com.zesty.cloud.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.zesty.cloud.R
import com.zesty.cloud.data.CloudDevice
import com.zesty.cloud.data.DeviceStatus
import com.zesty.cloud.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onConnect: (CloudDevice) -> Unit,
    private val onStop: (CloudDevice) -> Unit,
    private val onDelete: (CloudDevice) -> Unit,
    private val onRoot: (CloudDevice) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.VH>() {

    private val items = mutableListOf<CloudDevice>()

    fun submit(list: List<CloudDevice>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemDeviceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        if (position in items.indices) holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VH(private val b: ItemDeviceBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(d: CloudDevice) {
            val ctx = b.root.context
            b.tvName.text = d.name
            val ramGb = if (d.ramMb >= 1024) "${d.ramMb / 1024}GB" else "${d.ramMb}MB"
            b.tvMeta.text = "${d.countryCode} · Android ${d.androidVersion} · $ramGb · ${if (d.rooted) "ROOT" else "user"}"
            b.tvStatus.text = d.status.name
            val colorRes = when (d.status) {
                DeviceStatus.RUNNING -> R.color.zesty_success
                DeviceStatus.CREATING, DeviceStatus.INSTALLING -> R.color.zesty_accent
                DeviceStatus.ERROR -> R.color.zesty_error
                else -> R.color.zesty_text_sec
            }
            b.tvStatus.setTextColor(ContextCompat.getColor(ctx, colorRes))
            b.btnConnect.setOnClickListener { onConnect(d) }
            b.btnStop.setOnClickListener { onStop(d) }
            b.btnDelete.setOnClickListener { onDelete(d) }
            b.btnRoot.setOnClickListener { onRoot(d) }
            b.btnConnect.isEnabled = d.status == DeviceStatus.RUNNING
            b.btnRoot.isEnabled = d.rooted && d.status == DeviceStatus.RUNNING
            b.btnStop.isEnabled = d.status == DeviceStatus.RUNNING || d.status == DeviceStatus.INSTALLING
        }
    }
}
