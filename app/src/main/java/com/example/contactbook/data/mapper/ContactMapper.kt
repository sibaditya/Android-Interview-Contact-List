package com.example.contactbook.data.mapper

import com.example.contactbook.data.remote.ContactDto
import com.example.contactbook.domain.model.Contact

fun ContactDto.toDomain() = Contact(id = id ?: 0, name = name, phone = phone.orEmpty())
fun Contact.toDto() = ContactDto(id = id, name = name, phone = phone)
