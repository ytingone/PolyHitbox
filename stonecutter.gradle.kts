plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4" /* [SC] DO NOT EDIT */

stonecutter tasks {
    order("publishModrinth")
    order("publishCurseforge")
}

stonecutter handlers {
    inherit("aw", "classtweaker")
}

stonecutter parameters {
    replacements {
        string(eval(current.version, "< 26.1")) {
            replace(
                "classTweaker v1 official",
                "classTweaker v1 named",
            )
        }
    }
}
