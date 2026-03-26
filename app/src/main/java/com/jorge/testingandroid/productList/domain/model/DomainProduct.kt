package com.jorge.testingandroid.productList.domain.model

data class DomainProduct(
    val id:String,
    val name:String,
    val description:String,
    val price:Double,
    val category:String,
    val stock:Int,
    val imageUrl:String? = null
)
