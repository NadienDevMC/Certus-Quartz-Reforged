package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.document.LytRect;
import appeng.client.guidebook.document.block.LytBlock;
import appeng.client.guidebook.document.block.LytNode;
import appeng.client.guidebook.document.interaction.GuideTooltip;
import appeng.client.guidebook.document.interaction.InteractiveElement;
import appeng.client.guidebook.document.interaction.ItemTooltip;
import appeng.client.guidebook.layout.LayoutContext;
import appeng.client.guidebook.render.RenderContext;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Una receta dibujada por JEI dentro de una página de la guía. */
class LytJeiRecipe extends LytBlock implements InteractiveElement {
    // Margen con el que JEI 11.6 dibuja el marco alrededor de la receta
    private static final int DEFAULT_BORDER = 4;
    // Los JEI 11 posteriores al 11.6 tienen estos métodos y solo rotan los ítems de un tag al llamar a tick()
    private static final Method TICK = optionalMethod("tick");
    private static final Method RECT_WITH_BORDER = optionalMethod("getRectWithBorder");

    private final ResourceLocation recipeId;
    private final int width;
    private final int height;
    private final int border;
    // JEI rehace sus datos al recargar recursos o cambiar de mundo: la receta se vuelve a pedir
    private IJeiRuntime runtime;
    private IRecipeLayoutDrawable<?> layout;
    private long lastTick;
    private int mouseX;
    private int mouseY;

    private LytJeiRecipe(ResourceLocation recipeId, IJeiRuntime runtime, IRecipeLayoutDrawable<?> layout) {
        this.recipeId = recipeId;
        this.runtime = runtime;
        this.layout = layout;
        this.border = border(layout);
        Rect2i area = layout.getRect();
        this.width = area.getWidth() + 2 * border;
        this.height = area.getHeight() + 2 * border;
    }

    static Optional<LytBlock> create(ResourceLocation recipeId) {
        IJeiRuntime runtime = GuideJeiPlugin.runtime();
        if (runtime == null) {
            return Optional.empty();
        }
        return findLayout(runtime, recipeId).map(layout -> new LytJeiRecipe(recipeId, runtime, layout));
    }

    private static Optional<IRecipeLayoutDrawable<?>> findLayout(IJeiRuntime runtime, ResourceLocation recipeId) {
        IRecipeManager recipes = runtime.getRecipeManager();
        IFocusGroup focus = runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup();
        return recipes.createRecipeCategoryLookup().includeHidden().get()
                .<IRecipeLayoutDrawable<?>>map(category -> find(recipes, category, recipeId, focus))
                .filter(Objects::nonNull)
                .findFirst();
    }

    private static <T> IRecipeLayoutDrawable<T> find(IRecipeManager recipes, IRecipeCategory<T> category,
            ResourceLocation recipeId, IFocusGroup focus) {
        return recipes.createRecipeLookup(category.getRecipeType()).includeHidden().get()
                .filter(recipe -> recipeId.equals(category.getRegistryName(recipe)))
                .findFirst()
                .flatMap(recipe -> recipes.createRecipeLayoutDrawable(category, recipe, focus))
                .orElse(null);
    }

    private static Method optionalMethod(String name) {
        try {
            return IRecipeLayoutDrawable.class.getMethod(name);
        } catch (NoSuchMethodException olderJei) {
            return null;
        }
    }

    private static int border(IRecipeLayoutDrawable<?> layout) {
        if (RECT_WITH_BORDER == null) {
            return DEFAULT_BORDER;
        }
        try {
            Rect2i outer = (Rect2i) RECT_WITH_BORDER.invoke(layout);
            return (outer.getWidth() - layout.getRect().getWidth()) / 2;
        } catch (ReflectiveOperationException unexpected) {
            return DEFAULT_BORDER;
        }
    }

    /** La receta de la sesión actual de JEI, o null si JEI no está cargado en este momento. */
    private IRecipeLayoutDrawable<?> current() {
        IJeiRuntime now = GuideJeiPlugin.runtime();
        if (now != runtime) {
            runtime = now;
            layout = now == null ? null : findLayout(now, recipeId).orElse(null);
        }
        return layout;
    }

    // JEI 11.6 rota los ítems al dibujar; en los posteriores hace falta tick(), a 20 por segundo
    private void tick(IRecipeLayoutDrawable<?> recipe) {
        long now = Util.getMillis();
        if (TICK != null && now - lastTick >= 50) {
            lastTick = now;
            try {
                TICK.invoke(recipe);
            } catch (ReflectiveOperationException ignored) {
                // sin rotación
            }
        }
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
        return new LytRect(x, y, width, height);
    }

    @Override
    public void renderBatch(RenderContext context, MultiBufferSource buffers) {
    }

    @Override
    public void render(RenderContext context) {
        IRecipeLayoutDrawable<?> recipe = current();
        if (recipe == null) {
            return;
        }
        // el marco empieza antes que la receta en sí
        recipe.setPosition(bounds.x() + border, bounds.y() + border);
        try {
            tick(recipe);
            recipe.drawRecipe(context.poseStack(), -1, -1);
        } catch (IllegalStateException notReady) {
            // JEI aún no terminó de cargar (o ya se descargó): se dibuja en un fotograma posterior
        }
    }

    // La guía de AE2 no pasa el ratón a getTooltip(), pero antes de pedirlo busca el nodo bajo el cursor con este método
    @Override
    public LytNode pickNode(int x, int y) {
        if (!getBounds().contains(x, y)) {
            return null;
        }
        mouseX = x;
        mouseY = y;
        return this;
    }

    @Override
    public Optional<GuideTooltip> getTooltip() {
        IRecipeLayoutDrawable<?> recipe = current();
        if (recipe == null) {
            return Optional.empty();
        }
        try {
            return recipe.getItemStackUnderMouse(mouseX, mouseY).map(ItemTooltip::new);
        } catch (IllegalStateException notReady) {
            return Optional.empty();
        }
    }
}
