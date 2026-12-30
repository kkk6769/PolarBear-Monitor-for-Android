package PolarBear.Panel.Mobile.Workplace

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import PolarBear.Panel.Mobile.Workplace.model.ServerDisplay
import PolarBear.Panel.Mobile.Workplace.net.Repository

class MainActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ServerAdapter
    private lateinit var emptySettings: View
    private lateinit var emptyWaiting: View

    private val repoListener = object : Repository.Listener {
        override fun onData() = refresh()
        override fun onConnection(connected: Boolean) = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applySystemBarsPadding(findViewById(R.id.root))

        recycler = findViewById(R.id.recycler)
        emptySettings = findViewById(R.id.empty_settings)
        emptyWaiting = findViewById(R.id.empty_waiting)

        adapter = ServerAdapter { s -> openDetail(s) }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        findViewById<View>(R.id.btn_open_settings).setOnClickListener { openSettings() }

        requestNotificationPermission()
        PushRegistrar.ensureTokenAndReport(this)
    }

    override fun onResume() {
        super.onResume()
        Repository.addListener(repoListener)
        refresh()
    }

    override fun onPause() {
        super.onPause()
        Repository.removeListener(repoListener)
    }

    private fun refresh() {
        val url = Prefs.getDashboardUrl(this)
        if (url.isNullOrBlank()) {
            recycler.visibility = View.GONE
            emptyWaiting.visibility = View.GONE
            emptySettings.visibility = View.VISIBLE
            return
        }
        emptySettings.visibility = View.GONE
        val servers = Repository.servers
        adapter.submit(servers)
        if (servers.isEmpty()) {
            recycler.visibility = View.GONE
            emptyWaiting.visibility = View.VISIBLE
        } else {
            emptyWaiting.visibility = View.GONE
            recycler.visibility = View.VISIBLE
        }
    }

    private fun openDetail(s: ServerDisplay) {
        val intent = Intent(this, ServerDetailActivity::class.java)
        intent.putExtra(ServerDetailActivity.EXTRA_ID, s.id)
        startActivity(intent)
    }

    private fun openSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }
}
