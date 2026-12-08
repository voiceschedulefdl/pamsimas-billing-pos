package com.example.fdl.pamsimasbilling.ui.dialogs

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import java.util.Locale

@Composable
fun AdminUserDialog(
    context: Context,
    dataManager: DataManager,
    showMenu: Boolean,
    onDismiss: () -> Unit,
    onLockStateChanged: (Boolean) -> Unit
) {
    if (!showMenu) return

    val isIndonesian = remember {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        lang == "in" || lang == "id"
    }

    var showChangePassDialog by remember { mutableStateOf(false) }

    val menuTitle = if (isIndonesian) context.getString(R.string.au_menu_title_id) else context.getString(R.string.au_menu_title_en)
    val unlockBtnText = if (isIndonesian) context.getString(R.string.au_btn_unlock_id) else context.getString(R.string.au_btn_unlock_en)
    val lockBtnText = if (isIndonesian) context.getString(R.string.au_btn_lock_id) else context.getString(R.string.au_btn_lock_en)
    val changePassBtnText = if (isIndonesian) context.getString(R.string.au_btn_change_pass_id) else context.getString(R.string.au_btn_change_pass_en)
    val closeBtnText = if (isIndonesian) context.getString(R.string.au_btn_close_id) else context.getString(R.string.au_btn_close_en)

    val toastUnlocked = if (isIndonesian) context.getString(R.string.au_toast_unlocked_id) else context.getString(R.string.au_toast_unlocked_en)
    val toastLocked = if (isIndonesian) context.getString(R.string.au_toast_locked_id) else context.getString(R.string.au_toast_locked_en)
    val toastPassChanged = if (isIndonesian) context.getString(R.string.au_toast_pass_changed_id) else context.getString(R.string.au_toast_pass_changed_en)
    val toastPass4Digits = if (isIndonesian) context.getString(R.string.au_toast_pass_4_digits_id) else context.getString(R.string.au_toast_pass_4_digits_en)

    val changePassTitle = if (isIndonesian) context.getString(R.string.au_change_pass_title_id) else context.getString(R.string.au_change_pass_title_en)
    val changePassHint = if (isIndonesian) context.getString(R.string.au_change_pass_hint_id) else context.getString(R.string.au_change_pass_hint_en)
    val saveBtnText = if (isIndonesian) context.getString(R.string.au_btn_save_id) else context.getString(R.string.au_btn_save_en)
    val cancelBtnText = if (isIndonesian) context.getString(R.string.au_btn_cancel_id) else context.getString(R.string.au_btn_cancel_en)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = menuTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B4F72)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        onLockStateChanged(false)
                        onDismiss()
                        Toast.makeText(context, toastUnlocked, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE74C3C)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = unlockBtnText, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        onLockStateChanged(true)
                        onDismiss()
                        Toast.makeText(context, toastLocked, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = lockBtnText, color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showChangePassDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = changePassBtnText, fontWeight = FontWeight.Bold, color = Color(0xFF3498DB))
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF95A5A6))) {
                Text(text = closeBtnText, color = Color.White)
            }
        }
    )

    if (showChangePassDialog) {
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePassDialog = false },
            title = { Text(text = changePassTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(text = changePassHint, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPass = it },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPass.length == 4) {
                        dataManager.setAdminPassword(newPass)
                        Toast.makeText(context, toastPassChanged, Toast.LENGTH_SHORT).show()
                        showChangePassDialog = false
                    } else {
                        Toast.makeText(context, toastPass4Digits, Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(text = saveBtnText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePassDialog = false }) {
                    Text(text = cancelBtnText)
                }
            }
        )
    }
}