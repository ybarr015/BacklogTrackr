package com.x3vo.backlogtrackr.room.game_attribute_settings


enum class DefaultPlatforms(val platformName: String) {
    PC("PC"),
    PLAYSTATION("PlayStation"),
    XBOX("Xbox"),
    SWITCH("Switch"),
    MOBILE("Mobile")
}

fun DefaultPlatforms.toPlatformModel(): PlatformModel {
    return PlatformModel(this.platformName)
}

enum class DefaultPCStores(val storeName: String) {
    STEAM("Steam"),
    EPIC("Epic Games"),
    GOG("GOG"),
    UBISOFT("Ubisoft"),
    EA("EA")
}
fun DefaultPCStores.toPcStoreModel(): PCStoreModel {
    return PCStoreModel(this.storeName)
}

enum class DefaultGameProgress(val progressName: String){
    NOT_STARTED("Not Started"), // games that have not been played at all
    STARTED("Started"), // games that have been played a little but not committed to playing
    IN_PROGRESS("In Progress"), //games that are currently being played
    PAUSED("Paused"), //games that were in progress and still planning on playing but not active
    FINISHED("Finished"), // games that are beaten
    DROPPED("Dropped") //games that are decided not to play
}
fun DefaultGameProgress.toGameProgressModel(): GameProgressModel {
    return GameProgressModel(this.progressName)
}

val DefaultPlatformsSet = DefaultPlatforms.entries.map { it.toPlatformModel() }.toSet()
val PlatformPreviewSet: Set<PlatformModel> = HashSet(DefaultPlatformsSet)
val DefaultPCStoresSet = DefaultPCStores.entries.map { it.toPcStoreModel() }.toSet()
val PCStoresPreviewSet: Set<PCStoreModel> = HashSet(DefaultPCStoresSet)
val DefaultGameProgressSet = DefaultGameProgress.entries.map { it.toGameProgressModel() }.toSet()
val GameProgressPreviewSet: Set<GameProgressModel> = HashSet(DefaultGameProgressSet)

sealed interface GameAttribute{
    val name: String
}

data class PlatformModel(val platformName: String): GameAttribute {
    override val name: String = platformName
}
data class PCStoreModel(val pcStoreName: String): GameAttribute {
    override val name: String = pcStoreName
}
data class GameProgressModel(val progressName: String): GameAttribute {
    override val name: String = progressName
}