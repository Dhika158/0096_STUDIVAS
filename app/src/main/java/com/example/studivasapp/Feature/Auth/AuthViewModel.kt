package com.example.studivasapp.feature.auth

import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.core.data.json
import com.example.studivasapp.core.viewmodel.BaseViewModel

class AuthViewModel : BaseViewModel() {
    fun submit(register: Boolean, name: String, email: String, pass: String, confirm: String) = run {
        if (register) Repo.api.post("auth/register",
            json("full_name" to name, "email" to email, "password" to pass, "confirm_password" to confirm))
        Repo.login(email, pass)
    }
}