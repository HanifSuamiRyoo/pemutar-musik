object AppLinks {
    const val GITHUB_PROFILE = "https://github.com/USERNAME_KAMU"
    const val GITHUB_ISSUES = "https://github.com/USERNAME_KAMU/NAMA_REPO/issues/new"
    const val TRAKTEER = "https://trakteer.id/USERNAME_KAMU"
    const val BUG_EMAIL = "emailkamu@gmail.com"
}

@Composable
fun KreditAplikasiDialog(
    versionName: String = "1.0.0", // ganti BuildConfig.VERSION_NAME jika sudah aktif
    accentColor: Color = Color(0xFF42B4F5),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var versionTaps by remember { mutableIntStateOf(0) }
    var showQrisDialog by remember { mutableStateOf(false) } // opsional jika pakai DANA Bisnis

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF13141F)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Kredit Aplikasi",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(20.dp))

                // Avatar Hanif & Abyy + Easter Egg
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CreatorItem(
                        resId = R.drawable.avatar_hanif,
                        name = "Hanif",
                        role = "Creator",
                        ringColor = accentColor,
                        onClick = { uriHandler.openUri(AppLinks.GITHUB_PROFILE) }
                    )
                    CreatorItem(
                        resId = R.drawable.avatar_abyy,
                        name = "Abyy",
                        role = "Partner Dev",
                        ringColor = accentColor,
                        onClick = {
                            Toast.makeText(
                                context,
                                "Jangan cuma nge-tap aku doang, lagunya diputer dong Hanif~ 💙😝",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Kotak Versi + Easter Egg 5x Tap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1E2E))
                        .clickable {
                            versionTaps++
                            if (versionTaps >= 5) {
                                versionTaps = 0
                                Toast.makeText(
                                    context,
                                    "Easter egg ketemu! Dibuat sepenuh hati oleh Hanif × Abyy 🤫💋",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Pemutar Musik Offline",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Versi $versionName",
                        color = Color(0xFF9EA4BA),
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Tombol Dukung & Lapor Bug
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            // Pakai Trakteer:
                            uriHandler.openUri(AppLinks.TRAKTEER)
                            // Atau kalau pakai gambar QRIS DANA Bisnis:
                            // showQrisDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("☕ Dukung", color = accentColor, maxLines = 1) }

                    OutlinedButton(
                        onClick = {
                            // Opsi A: GitHub Issues
                            runCatching { uriHandler.openUri(AppLinks.GITHUB_ISSUES) }
                                .onFailure {
                                    // Opsi B: Fallback email
                                    val mail = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:${AppLinks.BUG_EMAIL}")
                                        putExtra(Intent.EXTRA_SUBJECT, "Laporan Bug v$versionName")
                                    }
                                    runCatching { context.startActivity(mail) }
                                }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("🐞 Lapor Bug", color = Color(0xFFE0E2F0), maxLines = 1) }
                }

                Spacer(Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = onDismiss) {
                        Text("Tutup", color = accentColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showQrisDialog) {
        AlertDialog(
            onDismissRequest = { showQrisDialog = false },
            containerColor = Color(0xFF13141F),
            title = { Text("Dukung Dev via QRIS", color = Color.White) },
            text = {
                Image(
                    painter = painterResource(R.drawable.qris_dana_bisnis),
                    contentDescription = "QRIS DANA Bisnis",
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                )
            },
            confirmButton = {
                TextButton(onClick = { showQrisDialog = false }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun CreatorItem(
    resId: Int,
    name: String,
    role: String,
    ringColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .border(2.5.dp, ringColor, CircleShape)
        )
        Spacer(Modifier.height(8.dp))
        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(role, color = Color(0xFF9EA4BA), fontSize = 12.sp)
    }
}
