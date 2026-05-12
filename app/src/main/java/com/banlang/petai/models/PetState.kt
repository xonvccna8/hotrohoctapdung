package com.banlang.petai.models

import kotlin.math.max
import kotlin.math.min

data class PetState(
    val species: PetSpecies = PetSpecies.CUN_PO,
    val name: String = PetSpecies.CUN_PO.displayName,
    val level: Int = 1,
    val exp: Int = 0,
    val happiness: Int = 72,
    val hunger: Int = 70,
    val health: Int = 74,
    val bodySize: Int = 22,
    val cleanliness: Int = 68,
    val coins: Int = 20,
    val stars: Int = 0,
    val totalQuestions: Int = 0,
    val streakDays: Int = 1,
    val bestSubject: Subject = Subject.MATH,
    val inventory: Map<RewardItem, Int> = defaultInventory()
) {
    val growthScale: Float
        get() = 0.42f + (bodySize.coerceIn(12, 100) / 100f) * 0.98f

    fun chooseSpecies(nextSpecies: PetSpecies): PetState {
        return copy(
            species = nextSpecies,
            name = nextSpecies.displayName
        )
    }

    fun applyAnswer(correct: Boolean, subject: Subject): PetState {
        return if (correct) {
            withExp(10).copy(
                bodySize = clamp(bodySize + 18),
                happiness = clamp(happiness + 4),
                hunger = clamp(hunger + 3),
                health = clamp(health + 1),
                stars = stars + 1,
                totalQuestions = totalQuestions + 1,
                bestSubject = subject
            )
        } else {
            copy(
                bodySize = max(12, bodySize - 12),
                happiness = clamp(happiness - 3),
                hunger = clamp(hunger - 6),
                health = clamp(health - 1),
                totalQuestions = totalQuestions + 1
            )
        }
    }

    fun applyReward(reward: RewardBundle, correctCount: Int, subject: Subject): PetState {
        val bonus = when (correctCount) {
            5 -> StatBonus(exp = 20, happiness = 6, hunger = 6, health = 5)
            3, 4 -> StatBonus(exp = 12, happiness = 4, hunger = 4, health = 3)
            1, 2 -> StatBonus(exp = 6, happiness = 2, hunger = 2, health = 1)
            else -> StatBonus(exp = 4, happiness = 1, hunger = 1, health = 0)
        }
        val nextInventory = inventory.toMutableMap()
        reward.items.forEach { (item, count) ->
            nextInventory[item] = (nextInventory[item] ?: 0) + count
        }

        return withExp(bonus.exp).copy(
            bodySize = clamp(bodySize + correctCount * 3),
            happiness = clamp(happiness + bonus.happiness),
            hunger = clamp(hunger + bonus.hunger),
            health = clamp(health + bonus.health),
            coins = coins + reward.coins,
            stars = stars + reward.stars,
            bestSubject = subject,
            inventory = nextInventory
        )
    }

    fun care(action: PetCareAction): CareAttempt {
        return when (action) {
            PetCareAction.FEED -> consumeItem(RewardItem.CORN) {
                copy(hunger = clamp(hunger + 18), happiness = clamp(happiness + 5), bodySize = clamp(bodySize + 5))
            }
            PetCareAction.WASH -> CareAttempt(
                petState = copy(cleanliness = clamp(cleanliness + 16), health = clamp(health + 2)),
                success = true,
                message = "Sạch rồi!"
            )
            PetCareAction.PLAY -> CareAttempt(
                petState = copy(happiness = clamp(happiness + 12), hunger = clamp(hunger - 4), bodySize = clamp(bodySize + 2)),
                success = true,
                message = "$name vui quá!"
            )
            PetCareAction.SLEEP -> CareAttempt(
                petState = copy(health = clamp(health + 12), happiness = clamp(happiness + 3)),
                success = true,
                message = "Ngủ ngon nhé!"
            )
            PetCareAction.DANCE -> CareAttempt(
                petState = copy(happiness = clamp(happiness + 10), hunger = clamp(hunger - 3), health = clamp(health + 1)),
                success = true,
                message = "$name nhảy múa rồi!"
            )
            PetCareAction.SING -> CareAttempt(
                petState = copy(happiness = clamp(happiness + 8), health = clamp(health + 1)),
                success = true,
                message = "$name hát vui quá!"
            )
        }
    }

    private fun consumeItem(item: RewardItem, transform: PetState.() -> PetState): CareAttempt {
        val count = inventory[item] ?: 0
        if (count <= 0) {
            return CareAttempt(this, false, "Học 5 câu để nhận thêm nhé!")
        }
        val nextInventory = inventory.toMutableMap()
        nextInventory[item] = max(0, count - 1)
        return CareAttempt(
            petState = transform().copy(inventory = nextInventory),
            success = true,
            message = "Ngon quá!"
        )
    }

    private fun withExp(addExp: Int): PetState {
        var nextLevel = level
        var nextExp = exp + addExp
        while (nextExp >= 100) {
            nextExp -= 100
            nextLevel += 1
        }
        return copy(level = nextLevel, exp = nextExp)
    }
}

data class RewardBundle(
    val coins: Int,
    val stars: Int,
    val items: Map<RewardItem, Int>,
    val message: String
)

data class GameResult(
    val subject: Subject,
    val gameName: String,
    val correctCount: Int,
    val totalCount: Int,
    val reward: RewardBundle
)

data class CareAttempt(
    val petState: PetState,
    val success: Boolean,
    val message: String
)

private data class StatBonus(
    val exp: Int,
    val happiness: Int,
    val hunger: Int,
    val health: Int
)

enum class RewardItem(val title: String, val icon: String) {
    CORN("Hạt ngô", "🌽"),
    GRASS("Cỏ non", "🌿"),
    FISH("Cá suối", "🐟"),
    BONE("Xương nhỏ", "🦴"),
    SCARF("Khăn thổ cẩm", "🧣"),
    HAT("Mũ nhỏ", "🧢"),
    SHIRT("Áo nhỏ", "👕"),
    STILT_HOUSE("Nền nhà sàn", "🏡"),
    TERRACE("Nền ruộng", "🌾")
}

enum class PetCareAction(val label: String, val icon: String) {
    FEED("Cho ăn", "🍚"),
    WASH("Tắm rửa", "🧼"),
    PLAY("Chơi đùa", "🎾"),
    SLEEP("Ngủ", "😴"),
    DANCE("Nhảy múa", "💃"),
    SING("Hát hò", "🎤")
}

enum class PetSpecies(
    val displayName: String,
    val typeName: String,
    val emoji: String,
    val trait: String
) {
    CUN_PO("Cún Pơ", "Chó bản", "🐶", "Nhanh nhẹn"),
    MIU_BAN("Miu Bản", "Mèo núi", "🐱", "Tinh mắt"),
    GA_CHIP("Gà Chíp", "Gà bản", "🐥", "Vui vẻ"),
    DE_NUI("Dê Núi", "Dê con", "🐐", "Leo giỏi"),
    TRAU_MAP("Trâu Mập", "Trâu con", "🐃", "Khỏe khoắn"),
    NGUA_PHA("Ngựa Pha", "Ngựa thồ", "🐴", "Bền bỉ"),
    VIT_SUOI("Vịt Suối", "Vịt con", "🦆", "Bơi giỏi"),
    UN_BAN("Ủn Bản", "Lợn bản", "🐷", "Hay ăn")
}

fun rewardFor(correctCount: Int): RewardBundle {
    return when (correctCount) {
        5 -> RewardBundle(
            coins = 30,
            stars = 5,
            items = mapOf(
                RewardItem.CORN to 2,
                RewardItem.GRASS to 2,
                RewardItem.FISH to 1,
                RewardItem.BONE to 1
            ),
            message = "Giỏi lắm!"
        )
        3, 4 -> RewardBundle(
            coins = 18,
            stars = 3,
            items = mapOf(
                RewardItem.CORN to 1,
                RewardItem.GRASS to 1,
                RewardItem.BONE to 1
            ),
            message = "Đúng rồi!"
        )
        1, 2 -> RewardBundle(
            coins = 10,
            stars = 1,
            items = mapOf(RewardItem.CORN to 1, RewardItem.GRASS to 1),
            message = "Cố lên nhé!"
        )
        else -> RewardBundle(
            coins = 5,
            stars = 1,
            items = mapOf(RewardItem.CORN to 1),
            message = "Học thêm để chăm thú nhé!"
        )
    }
}

private fun clamp(value: Int): Int = min(100, max(0, value))

private fun defaultInventory(): Map<RewardItem, Int> = mapOf(
    RewardItem.CORN to 2,
    RewardItem.GRASS to 1,
    RewardItem.FISH to 0,
    RewardItem.BONE to 1,
    RewardItem.SCARF to 1,
    RewardItem.HAT to 0,
    RewardItem.SHIRT to 0,
    RewardItem.STILT_HOUSE to 1,
    RewardItem.TERRACE to 0
)
