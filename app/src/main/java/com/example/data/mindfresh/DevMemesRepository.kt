package com.example.data.mindfresh

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

@Immutable
enum class DevMemeCategory(
  val id: String,
  val label: String,
  val accentHex: Long
) {
  ALL("all", "All", 0xFF7C3AED),
  PROGRAMMING("programming", "Programming", 0xFF2563EB),
  JAVA("java", "Java", 0xFFEA580C),
  PYTHON("python", "Python", 0xFF0284C7),
  CPP("cpp", "C/C++", 0xFF4F46E5),
  DEBUGGING("debugging", "Debugging", 0xFFE11D48),
  COLLEGE_LIFE("college", "College Life", 0xFF059669),
  EXAMS("exams", "Exams", 0xFFD97706),
  DEVELOPER_LIFE("devlife", "Developer Life", 0xFF9333EA),
  CODING_FAILS("fails", "Coding Fails", 0xFFDC2626)
}

@Immutable
data class DevMemeItem(
  val id: String,
  val caption: String,
  val category: DevMemeCategory,
  @DrawableRes val imageRes: Int,
  val aspectRatio: Float,
  val initialLikes: Int
)

object DevMemesRepository {

  val items: List<DevMemeItem> = listOf(
    // Programming (3)
    DevMemeItem(
      id = "prog_hello_world",
      caption = "Day 1 vs. Day 100 of learning to code",
      category = DevMemeCategory.PROGRAMMING,
      imageRes = R.drawable.meme_prog_hello_world,
      aspectRatio = 1.339f,
      initialLikes = 284
    ),
    DevMemeItem(
      id = "prog_cat_tcp",
      caption = "My code doing literally what I told it + TCP vs UDP",
      category = DevMemeCategory.PROGRAMMING,
      imageRes = R.drawable.meme_prog_cat_tcp,
      aspectRatio = 1.905f,
      initialLikes = 342
    ),
    DevMemeItem(
      id = "prog_light_mode",
      caption = "Accidentally switching to Light Mode at 2 AM",
      category = DevMemeCategory.PROGRAMMING,
      imageRes = R.drawable.meme_prog_light_mode,
      aspectRatio = 1.339f,
      initialLikes = 419
    ),

    // Java (6)
    DevMemeItem(
      id = "java_factory",
      caption = "OrderFactoryFactoryInterface — peak clean code",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_factory,
      aspectRatio = 0.891f,
      initialLikes = 398
    ),
    DevMemeItem(
      id = "java_big_monitor",
      caption = "One Java class name = one ultrawide screen",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_big_monitor,
      aspectRatio = 0.995f,
      initialLikes = 315
    ),
    DevMemeItem(
      id = "java_semicolon_love",
      caption = "True love in Java looks like this",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_semicolon_love,
      aspectRatio = 0.822f,
      initialLikes = 276
    ),
    DevMemeItem(
      id = "java_gru_lines",
      caption = "Never rank developers by lines of code",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_gru_lines,
      aspectRatio = 1.502f,
      initialLikes = 451
    ),
    DevMemeItem(
      id = "java_abstraction",
      caption = "Layers of abstraction level: Java",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_abstraction,
      aspectRatio = 1.004f,
      initialLikes = 229
    ),
    DevMemeItem(
      id = "java_starter_pack",
      caption = "The complete Java dev starter pack",
      category = DevMemeCategory.JAVA,
      imageRes = R.drawable.meme_java_starter_pack,
      aspectRatio = 0.737f,
      initialLikes = 364
    ),

    // Python (6)
    DevMemeItem(
      id = "python_indentation",
      caption = "Came for no semicolons, stayed for IndentationError",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_indentation,
      aspectRatio = 0.744f,
      initialLikes = 487
    ),
    DevMemeItem(
      id = "python_loki_true",
      caption = "Python when you write lowercase true",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_loki_true,
      aspectRatio = 1.419f,
      initialLikes = 356
    ),
    DevMemeItem(
      id = "python_bite_error",
      caption = "No, it hurts you with IndentationError",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_bite_error,
      aspectRatio = 1.005f,
      initialLikes = 412
    ),
    DevMemeItem(
      id = "python_posture",
      caption = "Posture check! Sit straight while coding",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_posture,
      aspectRatio = 1.000f,
      initialLikes = 508
    ),
    DevMemeItem(
      id = "python_snake_real",
      caption = "Expectation vs. reality of Python dev life",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_snake_real,
      aspectRatio = 0.911f,
      initialLikes = 263
    ),
    DevMemeItem(
      id = "python_vs_java",
      caption = "Python dev opening a Java file for the first time",
      category = DevMemeCategory.PYTHON,
      imageRes = R.drawable.meme_python_vs_java,
      aspectRatio = 0.964f,
      initialLikes = 338
    ),

    // C/C++ (3)
    DevMemeItem(
      id = "cpp_pointer_maze",
      caption = "Which way did **ptr even point?!",
      category = DevMemeCategory.CPP,
      imageRes = R.drawable.meme_cpp_pointer_maze,
      aspectRatio = 1.000f,
      initialLikes = 391
    ),
    DevMemeItem(
      id = "cpp_semicolon_train",
      caption = "One tiny missing ; stops the entire C++ build",
      category = DevMemeCategory.CPP,
      imageRes = R.drawable.meme_cpp_semicolon_train,
      aspectRatio = 1.339f,
      initialLikes = 445
    ),
    DevMemeItem(
      id = "cpp_segfault_box",
      caption = "Accessing arr[5] on a size-5 array: surprise!",
      category = DevMemeCategory.CPP,
      imageRes = R.drawable.meme_cpp_segfault_box,
      aspectRatio = 1.000f,
      initialLikes = 374
    ),

    // Debugging (3)
    DevMemeItem(
      id = "debug_commented_out",
      caption = "Bug officially resolved — technically",
      category = DevMemeCategory.DEBUGGING,
      imageRes = R.drawable.meme_debug_commented_out,
      aspectRatio = 0.966f,
      initialLikes = 468
    ),
    DevMemeItem(
      id = "debug_missing_comma",
      caption = "Two hours later: it was a single comma",
      category = DevMemeCategory.DEBUGGING,
      imageRes = R.drawable.meme_debug_missing_comma,
      aspectRatio = 0.994f,
      initialLikes = 327
    ),
    DevMemeItem(
      id = "debug_no_internet",
      caption = "Debugging offline hits different",
      category = DevMemeCategory.DEBUGGING,
      imageRes = R.drawable.meme_debug_no_internet,
      aspectRatio = 0.757f,
      initialLikes = 403
    ),

    // College Life (3)
    DevMemeItem(
      id = "college_lab_demo",
      caption = "Code works 5 seconds AFTER the professor leaves",
      category = DevMemeCategory.COLLEGE_LIFE,
      imageRes = R.drawable.meme_college_lab_demo,
      aspectRatio = 1.000f,
      initialLikes = 524
    ),
    DevMemeItem(
      id = "college_group_proj",
      caption = "Every college group coding project ever",
      category = DevMemeCategory.COLLEGE_LIFE,
      imageRes = R.drawable.meme_college_group_proj,
      aspectRatio = 1.339f,
      initialLikes = 496
    ),
    DevMemeItem(
      id = "college_student_vs_job",
      caption = "Student speed vs. salaried speed + Scooby bug",
      category = DevMemeCategory.COLLEGE_LIFE,
      imageRes = R.drawable.meme_college_student_vs_job,
      aspectRatio = 1.905f,
      initialLikes = 312
    ),

    // Exams (3)
    DevMemeItem(
      id = "exam_paper_rocket",
      caption = "Syllabus studied vs. actual CS exam paper",
      category = DevMemeCategory.EXAMS,
      imageRes = R.drawable.meme_exam_paper_rocket,
      aspectRatio = 1.339f,
      initialLikes = 541
    ),
    DevMemeItem(
      id = "exam_viva_404",
      caption = "Brain status during the CS viva: 404 Not Found",
      category = DevMemeCategory.EXAMS,
      imageRes = R.drawable.meme_exam_viva_404,
      aspectRatio = 1.000f,
      initialLikes = 478
    ),
    DevMemeItem(
      id = "exam_dry_run",
      caption = "Dry-running nested for-loops by hand in exams",
      category = DevMemeCategory.EXAMS,
      imageRes = R.drawable.meme_exam_dry_run,
      aspectRatio = 1.339f,
      initialLikes = 359
    ),

    // Developer Life (2)
    DevMemeItem(
      id = "dev_tony_snake",
      caption = "Meet Tony — zero bugs since day one",
      category = DevMemeCategory.DEVELOPER_LIFE,
      imageRes = R.drawable.meme_dev_tony_snake,
      aspectRatio = 1.034f,
      initialLikes = 294
    ),
    DevMemeItem(
      id = "dev_two_states",
      caption = "Switching between these two moods every 10 min",
      category = DevMemeCategory.DEVELOPER_LIFE,
      imageRes = R.drawable.meme_dev_two_states,
      aspectRatio = 1.346f,
      initialLikes = 436
    ),

    // Coding Fails (3)
    DevMemeItem(
      id = "fail_friday_push",
      caption = "Deploying to prod at 5 PM on a Friday",
      category = DevMemeCategory.CODING_FAILS,
      imageRes = R.drawable.meme_fail_friday_push,
      aspectRatio = 1.000f,
      initialLikes = 462
    ),
    DevMemeItem(
      id = "fail_css_center",
      caption = "Three hours later, the <div> is almost centered",
      category = DevMemeCategory.CODING_FAILS,
      imageRes = R.drawable.meme_fail_css_center,
      aspectRatio = 1.339f,
      initialLikes = 415
    ),
    DevMemeItem(
      id = "fail_noahs_code",
      caption = "Stitched together from 6 sources — somehow runs!",
      category = DevMemeCategory.CODING_FAILS,
      imageRes = R.drawable.meme_fail_noahs_code,
      aspectRatio = 0.792f,
      initialLikes = 389
    )
  )

  fun forCategory(category: DevMemeCategory): List<DevMemeItem> {
    return if (category == DevMemeCategory.ALL) items else items.filter { it.category == category }
  }
}
