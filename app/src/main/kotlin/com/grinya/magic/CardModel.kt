package com.grinya.magic

class CardModel {
    var id: String = ""
    var name: String = ""
    var element: String = ""
    var level: Int = 0
    var type: String = ""
    var attack: Int = 0
    var health: Int = 0
    var imageRes: String = ""
    var effect: String = ""
    var ability: String = ""

    var cost: Int = 0

    // Порядковый номер в колоде — для атласов-заглушек
    @Transient var index: Int = 0
    // Потолок лечения: для существ равен стартовому здоровью, для заклинаний — 0
    @Transient var maxHealth: Int = 0

    fun clone(): CardModel {
        val c = CardModel()
        c.id = id; c.name = name; c.element = element; c.level = level
        c.type = type; c.attack = attack; c.health = health
        c.imageRes = imageRes; c.effect = effect; c.ability = ability
        c.cost = cost; c.index = index; c.maxHealth = maxHealth
        return c
    }
}
