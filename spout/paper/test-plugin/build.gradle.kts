import java.awt.image.BufferedImage
import javax.imageio.ImageIO

version = "1.0.0-SNAPSHOT"

// Uncomment the lines below to include the dev bundle
// (after having published it by calling the script at gradle-bin/refreshTestPluginDevBundle)
// plugins { id("io.papermc.paperweight.userdev") version "2.0.0-beta.19" }
// dependencies { paperweight.paperDevBundle(rootProject.version, "spout.server.paper") }

repositories {
    mavenLocal()
}

dependencies {
    compileOnly(project(":spout-api"))
}

// Reuse the brown fire example's models, animation timings and block definition.
val generateFireColors = tasks.register("generateFireColors") {
    val resources = layout.projectDirectory.dir("src/main/resources")
    val templates = resources.asFileTree.matching {
        include("data_pack/data/colored_fire/block/brown_fire.json")
        include("resource_pack/assets/colored_fire/**/brown_fire*")
    }
    val output = layout.buildDirectory.dir("generated/fireColors")
    inputs.files(templates).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(output)

    doLast {
        val colors = mapOf(
            "red" to 0xff2420, "orange" to 0xff8410, "yellow" to 0xffe128,
            "lime" to 0x94ef22, "green" to 0x189938, "cyan" to 0x00b7ac,
            "light_blue" to 0x64d9ff, "blue" to 0x2846ef, "purple" to 0x8e35e6,
            "magenta" to 0xe328c8, "pink" to 0xff91b7, "white" to 0xf2f7ff,
            "light_gray" to 0xb5b9bc, "gray" to 0x606574, "black" to 0x1b1823
        )
        for (template in templates) {
            val path = template.relativeTo(resources.asFile).invariantSeparatorsPath
            val sprite = if (template.extension == "png") ImageIO.read(template) else null
            for ((color, rgb) in colors) {
                val target = output.get().file(path.replace("brown_fire", "${color}_fire")).asFile
                target.parentFile.mkdirs()
                if (sprite == null) {
                    val mapColor = when (color) {
                        "white" -> "snow"
                        "lime" -> "color_light_green"
                        else -> "color_$color"
                    }
                    target.writeText(template.readText()
                        .replace("brown_fire", "${color}_fire")
                        .replace("minecraft:color_brown", "minecraft:$mapColor"))
                    continue
                }

                // Use the brown sprite's red channel as a brightness ramp. Keep the
                // original alpha and fade the hottest parts of the flame to white.
                val image = BufferedImage(sprite.width, sprite.height, BufferedImage.TYPE_INT_ARGB)
                for (y in 0 until sprite.height) for (x in 0 until sprite.width) {
                    val pixel = sprite.getRGB(x, y)
                    val heat = (pixel ushr 16) and 255
                    fun channel(shift: Int): Int {
                        val base = (rgb ushr shift) and 255
                        return if (heat <= 120) base * heat / 120
                        else base + (255 - base) * (heat - 120) / 135
                    }
                    image.setRGB(x, y, (pixel and 0xff000000.toInt()) or
                        (channel(16) shl 16) or (channel(8) shl 8) or channel(0))
                }
                ImageIO.write(image, "png", target)
            }
        }
    }
}

tasks.processResources {
    from(generateFireColors)
    val props = mapOf(
        "version" to project.version,
        "apiversion" to "\"${rootProject.providers.gradleProperty("apiVersion").get()}\"",
    )
    inputs.properties(props)
    filesMatching("paper-plugin.yml") {
        expand(props)
    }
}
