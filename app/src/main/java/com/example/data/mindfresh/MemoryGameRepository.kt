package com.example.data.mindfresh

import androidx.annotation.DrawableRes
import com.example.R
import kotlin.random.Random

enum class MemoryCategory(
  val id: String,
  val label: String,
  val shortLabel: String,
  val badgeText: String
) {
  ALL("all", "All Mix", "Mix", "ALL"),
  PROGRAMMING("programming", "Programming", "Code", "</>"),
  TECHNOLOGY("technology", "Technology", "Tech", "AI"),
  EMOJIS("emojis", "Emojis", "Emoji", ":)"),
  FRUITS("fruits", "Fruits", "Fruits", "FR"),
  ANIMALS("animals", "Animals", "Pets", "AN"),
  VEHICLES("vehicles", "Vehicles", "Rides", "VH"),
  FUN_OBJECTS("fun_objects", "Fun Objects", "Fun", "FN")
}

enum class MemoryDifficulty(
  val id: String,
  val label: String,
  val gridLabel: String,
  val portraitCols: Int,
  val wideCols: Int,
  val pairs: Int,
  val threeStarMoves: Int,
  val twoStarMoves: Int
) {
  EASY(
    id = "easy",
    label = "Easy",
    gridLabel = "4×3",
    portraitCols = 4,
    wideCols = 4,
    pairs = 6,
    threeStarMoves = 9,
    twoStarMoves = 13
  ),
  MEDIUM(
    id = "medium",
    label = "Medium",
    gridLabel = "4×4",
    portraitCols = 4,
    wideCols = 4,
    pairs = 8,
    threeStarMoves = 13,
    twoStarMoves = 18
  ),
  HARD(
    id = "hard",
    label = "Hard",
    gridLabel = "4×6",
    portraitCols = 4,
    wideCols = 6,
    pairs = 12,
    threeStarMoves = 20,
    twoStarMoves = 28
  ),
  EXPERT(
    id = "expert",
    label = "Expert",
    gridLabel = "6×6",
    portraitCols = 6,
    wideCols = 6,
    pairs = 18,
    threeStarMoves = 30,
    twoStarMoves = 42
  );

  fun nextOrNull(): MemoryDifficulty? = when (this) {
    EASY -> MEDIUM
    MEDIUM -> HARD
    HARD -> EXPERT
    EXPERT -> null
  }
}

data class MemoryCardAsset(
  val id: String,
  val label: String,
  val category: MemoryCategory,
  @param:DrawableRes val drawableRes: Int,
  val fileName: String
)

data class MemoryBoardCard(
  val uid: Int,
  val asset: MemoryCardAsset,
  val isRevealed: Boolean = false,
  val isMatched: Boolean = false
)

data class MemoryDeckResult(
  val cards: List<MemoryBoardCard>,
  val pureCategoryPairs: Int,
  val bonusPairs: Int
)

object MemoryGameRepository {

  val allAssets: List<MemoryCardAsset> = listOf(
    // PROGRAMMING (12)
    MemoryCardAsset("prog_laptop", "Coding Laptop", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_laptop, "mem_prog_laptop.jpg"),
    MemoryCardAsset("prog_java", "Java Cup", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_java, "mem_prog_java.jpg"),
    MemoryCardAsset("prog_python", "Python", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_python, "mem_prog_python.jpg"),
    MemoryCardAsset("prog_c", "C Language", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_c, "mem_prog_c.jpg"),
    MemoryCardAsset("prog_cpp", "C++", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_cpp, "mem_prog_cpp.jpg"),
    MemoryCardAsset("prog_linux", "Linux Tux", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_linux, "mem_prog_linux.jpg"),
    MemoryCardAsset("prog_docker", "Docker Whale", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_docker, "mem_prog_docker.jpg"),
    MemoryCardAsset("prog_git", "Git Branch", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_git, "mem_prog_git.jpg"),
    MemoryCardAsset("prog_terminal", "Terminal", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_terminal, "mem_prog_terminal.jpg"),
    MemoryCardAsset("prog_js", "JavaScript", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_js, "mem_prog_js.jpg"),
    MemoryCardAsset("prog_database", "Cloud DB", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_database, "mem_prog_database.jpg"),
    MemoryCardAsset("prog_server", "Cloud Server", MemoryCategory.PROGRAMMING, R.drawable.mem_prog_server, "mem_prog_server.jpg"),

    // TECHNOLOGY (12)
    MemoryCardAsset("tech_robot", "AI Robot", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_robot, "mem_tech_robot.jpg"),
    MemoryCardAsset("tech_windows", "Windows OS", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_windows, "mem_tech_windows.jpg"),
    MemoryCardAsset("tech_headphones", "Headphones", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_headphones, "mem_tech_headphones.jpg"),
    MemoryCardAsset("tech_smartphone", "Smartphone", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_smartphone, "mem_tech_smartphone.jpg"),
    MemoryCardAsset("tech_camera", "DSLR Camera", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_camera, "mem_tech_camera.jpg"),
    MemoryCardAsset("tech_vr", "VR Headset", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_vr, "mem_tech_vr.jpg"),
    MemoryCardAsset("tech_drone", "Quad Drone", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_drone, "mem_tech_drone.jpg"),
    MemoryCardAsset("tech_chip", "CPU Chip", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_chip, "mem_tech_chip.jpg"),
    MemoryCardAsset("tech_satellite", "Satellite", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_satellite, "mem_tech_satellite.jpg"),
    MemoryCardAsset("tech_atom", "Quantum Atom", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_atom, "mem_tech_atom.jpg"),
    MemoryCardAsset("tech_hologram", "Hologram", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_hologram, "mem_tech_hologram.jpg"),
    MemoryCardAsset("tech_telescope", "Telescope", MemoryCategory.TECHNOLOGY, R.drawable.mem_tech_telescope, "mem_tech_telescope.jpg"),

    // EMOJIS (8)
    MemoryCardAsset("emoji_wink", "Wink Tongue", MemoryCategory.EMOJIS, R.drawable.mem_emoji_wink, "mem_emoji_wink.jpg"),
    MemoryCardAsset("emoji_laugh", "Laugh Tears", MemoryCategory.EMOJIS, R.drawable.mem_emoji_laugh, "mem_emoji_laugh.jpg"),
    MemoryCardAsset("emoji_cool", "Cool Shades", MemoryCategory.EMOJIS, R.drawable.mem_emoji_cool, "mem_emoji_cool.jpg"),
    MemoryCardAsset("emoji_heart_eyes", "Heart Eyes", MemoryCategory.EMOJIS, R.drawable.mem_emoji_heart_eyes, "mem_emoji_heart_eyes.jpg"),
    MemoryCardAsset("emoji_think", "Thinking", MemoryCategory.EMOJIS, R.drawable.mem_emoji_think, "mem_emoji_think.jpg"),
    MemoryCardAsset("emoji_kiss", "Kiss Heart", MemoryCategory.EMOJIS, R.drawable.mem_emoji_kiss, "mem_emoji_kiss.jpg"),
    MemoryCardAsset("emoji_blush", "Warm Smile", MemoryCategory.EMOJIS, R.drawable.mem_emoji_blush, "mem_emoji_blush.jpg"),
    MemoryCardAsset("emoji_sleep", "Sleepy Zzz", MemoryCategory.EMOJIS, R.drawable.mem_emoji_sleep, "mem_emoji_sleep.jpg"),

    // FRUITS (8)
    MemoryCardAsset("fruit_apple", "Red Apple", MemoryCategory.FRUITS, R.drawable.mem_fruit_apple, "mem_fruit_apple.jpg"),
    MemoryCardAsset("fruit_banana", "Bananas", MemoryCategory.FRUITS, R.drawable.mem_fruit_banana, "mem_fruit_banana.jpg"),
    MemoryCardAsset("fruit_orange", "Orange", MemoryCategory.FRUITS, R.drawable.mem_fruit_orange, "mem_fruit_orange.jpg"),
    MemoryCardAsset("fruit_grapes", "Purple Grapes", MemoryCategory.FRUITS, R.drawable.mem_fruit_grapes, "mem_fruit_grapes.jpg"),
    MemoryCardAsset("fruit_watermelon", "Watermelon", MemoryCategory.FRUITS, R.drawable.mem_fruit_watermelon, "mem_fruit_watermelon.jpg"),
    MemoryCardAsset("fruit_strawberry", "Strawberry", MemoryCategory.FRUITS, R.drawable.mem_fruit_strawberry, "mem_fruit_strawberry.jpg"),
    MemoryCardAsset("fruit_pineapple", "Pineapple", MemoryCategory.FRUITS, R.drawable.mem_fruit_pineapple, "mem_fruit_pineapple.jpg"),
    MemoryCardAsset("fruit_mango", "Golden Mango", MemoryCategory.FRUITS, R.drawable.mem_fruit_mango, "mem_fruit_mango.jpg"),

    // ANIMALS (12)
    MemoryCardAsset("animal_kitten", "Cute Kitten", MemoryCategory.ANIMALS, R.drawable.mem_animal_kitten, "mem_animal_kitten.jpg"),
    MemoryCardAsset("animal_puppy", "Happy Puppy", MemoryCategory.ANIMALS, R.drawable.mem_animal_puppy, "mem_animal_puppy.jpg"),
    MemoryCardAsset("animal_panda", "Panda Bear", MemoryCategory.ANIMALS, R.drawable.mem_animal_panda, "mem_animal_panda.jpg"),
    MemoryCardAsset("animal_lion", "Lion Cub", MemoryCategory.ANIMALS, R.drawable.mem_animal_lion, "mem_animal_lion.jpg"),
    MemoryCardAsset("animal_elephant", "Elephant", MemoryCategory.ANIMALS, R.drawable.mem_animal_elephant, "mem_animal_elephant.jpg"),
    MemoryCardAsset("animal_giraffe", "Giraffe", MemoryCategory.ANIMALS, R.drawable.mem_animal_giraffe, "mem_animal_giraffe.jpg"),
    MemoryCardAsset("animal_penguin", "Penguin", MemoryCategory.ANIMALS, R.drawable.mem_animal_penguin, "mem_animal_penguin.jpg"),
    MemoryCardAsset("animal_tiger", "Tiger Cub", MemoryCategory.ANIMALS, R.drawable.mem_animal_tiger, "mem_animal_tiger.jpg"),
    MemoryCardAsset("animal_rabbit", "White Bunny", MemoryCategory.ANIMALS, R.drawable.mem_animal_rabbit, "mem_animal_rabbit.jpg"),
    MemoryCardAsset("animal_frog", "Green Frog", MemoryCategory.ANIMALS, R.drawable.mem_animal_frog, "mem_animal_frog.jpg"),
    MemoryCardAsset("animal_sheep", "Fluffy Sheep", MemoryCategory.ANIMALS, R.drawable.mem_animal_sheep, "mem_animal_sheep.jpg"),
    MemoryCardAsset("animal_cow", "Cute Cow", MemoryCategory.ANIMALS, R.drawable.mem_animal_cow, "mem_animal_cow.jpg"),

    // VEHICLES (12)
    MemoryCardAsset("vehicle_car", "Sports Car", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_car, "mem_vehicle_car.jpg"),
    MemoryCardAsset("vehicle_moto", "Motorcycle", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_moto, "mem_vehicle_moto.jpg"),
    MemoryCardAsset("vehicle_bus", "School Bus", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_bus, "mem_vehicle_bus.jpg"),
    MemoryCardAsset("vehicle_plane", "Airplane", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_plane, "mem_vehicle_plane.jpg"),
    MemoryCardAsset("vehicle_rocket", "Space Rocket", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_rocket, "mem_vehicle_rocket.jpg"),
    MemoryCardAsset("vehicle_balloon", "Air Balloon", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_balloon, "mem_vehicle_balloon.jpg"),
    MemoryCardAsset("vehicle_bicycle", "Bicycle", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_bicycle, "mem_vehicle_bicycle.jpg"),
    MemoryCardAsset("vehicle_train", "Steam Train", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_train, "mem_vehicle_train.jpg"),
    MemoryCardAsset("vehicle_ufo", "Cosmic UFO", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_ufo, "mem_vehicle_ufo.jpg"),
    MemoryCardAsset("vehicle_jet", "Fighter Jet", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_jet, "mem_vehicle_jet.jpg"),
    MemoryCardAsset("vehicle_submarine", "Submarine", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_submarine, "mem_vehicle_submarine.jpg"),
    MemoryCardAsset("vehicle_bullet", "Bullet Train", MemoryCategory.VEHICLES, R.drawable.mem_vehicle_bullet, "mem_vehicle_bullet.jpg"),

    // FUN OBJECTS (12)
    MemoryCardAsset("fun_controller", "Gamepad", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_controller, "mem_fun_controller.jpg"),
    MemoryCardAsset("fun_trophy", "Gold Trophy", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_trophy, "mem_fun_trophy.jpg"),
    MemoryCardAsset("fun_lightbulb", "Lightbulb", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_lightbulb, "mem_fun_lightbulb.jpg"),
    MemoryCardAsset("fun_gift", "Gift Box", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_gift, "mem_fun_gift.jpg"),
    MemoryCardAsset("fun_candy", "Swirl Candy", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_candy, "mem_fun_candy.jpg"),
    MemoryCardAsset("fun_crown", "Royal Crown", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_crown, "mem_fun_crown.jpg"),
    MemoryCardAsset("fun_potion", "Magic Potion", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_potion, "mem_fun_potion.jpg"),
    MemoryCardAsset("fun_key", "Golden Key", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_key, "mem_fun_key.jpg"),
    MemoryCardAsset("fun_treasure", "Treasure Chest", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_treasure, "mem_fun_treasure.jpg"),
    MemoryCardAsset("fun_compass", "Compass", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_compass, "mem_fun_compass.jpg"),
    MemoryCardAsset("fun_guitar", "Electric Guitar", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_guitar, "mem_fun_guitar.jpg"),
    MemoryCardAsset("fun_dice", "Lucky Dice", MemoryCategory.FUN_OBJECTS, R.drawable.mem_fun_dice, "mem_fun_dice.jpg")
  )

  fun assetsFor(category: MemoryCategory): List<MemoryCardAsset> {
    return if (category == MemoryCategory.ALL) allAssets
    else allAssets.filter { it.category == category }
  }

  fun countFor(category: MemoryCategory): Int = assetsFor(category).size

  fun buildShuffledDeck(
    category: MemoryCategory,
    difficulty: MemoryDifficulty,
    random: Random = Random.Default
  ): MemoryDeckResult {
    val targetPairs = difficulty.pairs
    val primary = assetsFor(category).shuffled(random)
    val chosenPrimary = primary.take(targetPairs)
    val bonusNeeded = (targetPairs - chosenPrimary.size).coerceAtLeast(0)
    val bonus = if (bonusNeeded > 0) {
      val usedIds = chosenPrimary.mapTo(HashSet()) { it.id }
      allAssets.filterNot { it.id in usedIds }.shuffled(random).take(bonusNeeded)
    } else {
      emptyList()
    }
    val chosenAssets = chosenPrimary + bonus
    val doubledShuffled = (chosenAssets + chosenAssets).shuffled(random)
    val cards = doubledShuffled.mapIndexed { index, asset ->
      MemoryBoardCard(uid = index, asset = asset)
    }
    return MemoryDeckResult(
      cards = cards,
      pureCategoryPairs = chosenPrimary.size,
      bonusPairs = bonus.size
    )
  }

  fun computeStars(difficulty: MemoryDifficulty, moves: Int): Int = when {
    moves <= difficulty.threeStarMoves -> 3
    moves <= difficulty.twoStarMoves -> 2
    else -> 1
  }
}
