package com.zesty.cloud.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.zesty.cloud.R
import com.zesty.cloud.ZestyApp
import com.zesty.cloud.data.Catalog
import com.zesty.cloud.data.CreateDeviceRequest
import com.zesty.cloud.databinding.ActivityMainBinding
import com.zesty.cloud.service.CloudKeepAliveService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: DeviceAdapter
    private val repo get() = ZestyApp.instance.repo
    private val prefs get() = ZestyApp.instance.prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        adapter = DeviceAdapter(
            onConnect = { d ->
                startActivity(
                    Intent(this, CloudPhoneActivity::class.java)
                        .putExtra("device_id", d.id)
                        .putExtra("device_name", d.name)
                )
            },
            onStop = { d ->
                lifecycleScope.launch {
                    repo.stopDevice(d.id)
                    refresh()
                }
            },
            onDelete = { d ->
                lifecycleScope.launch {
                    repo.deleteDevice(d.id)
                    refresh()
                }
            },
            onRoot = { d ->
                lifecycleScope.launch {
                    val out = repo.rootShell(d.id, "id")
                    Toast.makeText(this@MainActivity, out, Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.swipe.setOnRefreshListener { refresh() }
        binding.fabCreate.setOnClickListener { showCreateDialog() }
        binding.tvCredit.text = getString(R.string.credit)

        ensureKeepAlive()
        refresh()
    }

    private fun ensureKeepAlive() {
        if (!prefs.keepAlive) return
        val i = Intent(this, CloudKeepAliveService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i)
        } else {
            startService(i)
        }
    }

    private fun refresh() {
        lifecycleScope.launch {
            binding.swipe.isRefreshing = true
            try {
                val list = repo.listDevices()
                adapter.submit(list)
                binding.tvEmpty.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.tvSubtitle.text =
                    "${list.size} devices · Unlimited ${if (prefs.unlimitedMode) "ON" else "OFF"}"
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, e.message ?: "Error", Toast.LENGTH_SHORT).show()
            } finally {
                binding.swipe.isRefreshing = false
            }
        }
    }

    private fun showCreateDialog() {
        val countries = Catalog.countries.map { "${it.flag} ${it.name}" }.toTypedArray()
        val androids = Catalog.androidVersions.toTypedArray()
        val specs = Catalog.specs.map { it.label }.toTypedArray()

        val view = layoutInflater.inflate(R.layout.dialog_create_device, null)
        val etName = view.findViewById<android.widget.EditText>(R.id.etName)
        val spCountry = view.findViewById<android.widget.Spinner>(R.id.spCountry)
        val spAndroid = view.findViewById<android.widget.Spinner>(R.id.spAndroid)
        val spSpec = view.findViewById<android.widget.Spinner>(R.id.spSpec)
        val swRoot = view.findViewById<android.widget.Switch>(R.id.swRoot)
        val swFf = view.findViewById<android.widget.Switch>(R.id.swFreeFire)

        spCountry.adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, countries
        )
        spAndroid.adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, androids
        )
        spSpec.adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, specs
        )

        val countryIdx = Catalog.countries
            .indexOfFirst { it.code == prefs.defaultCountry }
            .coerceAtLeast(0)
        val androidIdx = Catalog.androidVersions
            .indexOf(prefs.defaultAndroid)
            .coerceAtLeast(0)
        spCountry.setSelection(countryIdx)
        spAndroid.setSelection(androidIdx)
        swRoot.isChecked = prefs.defaultRoot
        swFf.isChecked = prefs.autoFreeFire

        AlertDialog.Builder(this)
            .setTitle(R.string.create_device)
            .setView(view)
            .setPositiveButton("Create") { _, _ ->
                val cIdx = spCountry.selectedItemPosition.coerceIn(0, Catalog.countries.lastIndex)
                val aIdx = spAndroid.selectedItemPosition.coerceIn(0, Catalog.androidVersions.lastIndex)
                val sIdx = spSpec.selectedItemPosition.coerceIn(0, Catalog.specs.lastIndex)
                val country = Catalog.countries[cIdx]
                val spec = Catalog.specs[sIdx]
                val req = CreateDeviceRequest(
                    name = etName.text?.toString().orEmpty(),
                    countryCode = country.code,
                    androidVersion = Catalog.androidVersions[aIdx],
                    cores = spec.cores,
                    ramMb = spec.ramMb,
                    storageGb = spec.storageGb,
                    rooted = swRoot.isChecked,
                    autoInstallFreeFire = swFf.isChecked
                )
                lifecycleScope.launch {
                    Toast.makeText(this@MainActivity, R.string.creating, Toast.LENGTH_SHORT).show()
                    try {
                        repo.createDevice(req)
                        refresh()
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            e.message ?: "Create failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_settings ->
                startActivity(Intent(this, SettingsActivity::class.java))
            R.id.action_manager ->
                startActivity(Intent(this, DeviceManagerActivity::class.java))
            R.id.action_refresh -> refresh()
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }
}
