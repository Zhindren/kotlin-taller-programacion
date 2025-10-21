package cl.restaurant.menu.model

class CuentaMesa(val mesa: Int) {
    private val _items: MutableList<ItemMesa> = mutableListOf()

    var aceptarPropina: Boolean = true

    // Crear ItemMesa y agregar a la cuenta
    fun agregarItem(itemMenu: ItemMenu, cantidad: Int) {
        val nuevoItemMesa = ItemMesa(itemMenu, cantidad)
        _items.add(nuevoItemMesa)
    }

    fun agregarItem(itemMesa: ItemMesa) {
        _items.add(itemMesa)
    }

    fun calcularTotalSinPropina(): Int {
        var total = 0
        for (item in _items) {
            total += item.calcularSubtotal()
        }
        return total
    }


    fun calcularPropina(): Int {
        if (!aceptarPropina) {
            return 0
        }

        val total = calcularTotalSinPropina()
        return (total * 0.1).toInt()
    }

    fun calcularTotalConPropina(): Int {
        return calcularTotalSinPropina() + calcularPropina()
    }

}