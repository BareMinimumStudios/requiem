"""Adapt the shared Kotlin screens at build time, keeping gameplay code in one place."""
import shutil
import sys
from pathlib import Path


def classic(source):
    return (source.replace("minecraft?.timer?.getGameTimeDeltaPartialTick(false) ?: partialTick", "minecraft?.frameTime ?: 0f")
            .replace("renderBackground(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float)",
                     "renderBackground(graphics: GuiGraphics)")
            .replace("super.renderBackground(graphics, mouseX, mouseY, partialTick)", "super.renderBackground(graphics)"))


def modern(source):
    # The extractor owns pointer coordinates in 26.4, including during level loading.
    source = source.replace("graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float",
                            "graphics: GuiGraphicsExtractor")
    source = source.replace("(graphics, mouseX, mouseY, partialTick)", "(graphics)")
    source = source.replace("mouseX.toFloat()", "graphics.mouseX().toFloat()")
    source = source.replace("mouseY.toFloat()", "graphics.mouseY().toFloat()")
    source = source.replace(".visible", ".isVisible").replace("isHoveredOrFocused", "(isHovered || isFocused)")
    source = source.replace("import net.minecraft.commands.Commands\n",
                            "import net.minecraft.commands.Commands\nimport net.minecraft.server.permissions.PermissionCheck\n"
                            "import net.minecraft.server.permissions.Permissions\n")
    # The suggestion tree requires Minecraft's serializable wrapper for both release commands.
    source = source.replace("com.mojang.brigadier.arguments.IntegerArgumentType", "net.minecraft.commands.arguments.IntegerArgument")
    source = source.replace("IntegerArgumentType.", "IntegerArgument.")
    source = source.replace("Commands.LEVEL_ADMINS", "PermissionCheck.Require(Permissions.COMMANDS_ADMIN)")
    source = source.replace("Commands.LEVEL_GAMEMASTERS", "PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)")
    source = source.replace("import net.minecraft.sounds.SoundEvent", "import net.minecraft.core.Holder\nimport net.minecraft.sounds.SoundEvent")
    source = source.replace("SimpleSoundInstance.forUI(event,", "SimpleSoundInstance.forUI(Holder.direct(event),")
    source = source.replace("import com.mojang.renderpearl.api.pipeline.RenderPipeline\n",
                            "import com.mojang.blaze3d.pipeline.RenderPipeline\n" if "EtherealSky {" in source else "")
    source = source.replace("import net.minecraft.client.renderer.RenderPipelines", "import net.minecraft.client.gui.GuiPipeline")
    source = source.replace("RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)", """RenderPipeline.builder().apply {
            val gui = GuiPipeline.DEFAULT.pipeline()
            gui.bindGroupLayouts.forEach { withBindGroupLayout(it) }
            gui.colorTargetStates.forEachIndexed { index, state -> if (state != null) withColorTargetState(index, state) }
        }""")
    source = source.replace("private val pipeline =\n", "private val shader =\n")
    source = source.replace(".build()\n\n    fun render(", ".build()\n    private val pipeline = GuiPipeline.of { shader }\n\n    fun render(")
    source = source.replace("pipeline(): RenderPipeline", "pipeline(): GuiPipeline")
    source = source.replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED").replace("RenderPipelines.GUI", "GuiPipeline.DEFAULT")
    source = source.replace("target.colorTextureView), checkNotNull(target.depthTextureView)", "target.colorTextureView)")
    return source


def generate(mc):
    legacy = mc == "1.20.1"
    base = Path("src", "1.21.1" if legacy else "26.3", "loaderShared", "kotlin")
    dest = Path("build", mc, "adapted")
    if dest.exists():
        shutil.rmtree(dest)
    for file in base.rglob("*.kt"):
        if legacy and file.name in {"Vertices.kt", "RequiemId.kt"}:
            continue
        if not legacy and file.name == "MemoryUpload.kt":
            continue
        target = dest / file.relative_to(base)
        target.parent.mkdir(parents=True, exist_ok=True)
        source = file.read_text(encoding="utf8")
        target.write_text((classic if legacy else modern)(source), encoding="utf8")


if __name__ == "__main__":
    if sys.argv[1] not in {"1.20.1", "26.4", "26.4.1"}:
        raise SystemExit("This target uses its own sources")
    generate(sys.argv[1])
