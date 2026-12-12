package nadiendev.certusquartzreforged.client.guide;

import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.document.interaction.ItemTooltip;
import guideme.layout.LayoutContext;
import guideme.render.RenderContext;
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
    private final ResourceLocation recipeId;
    private final int width;
    private final int height;
    // JEI rehace sus datos al recargar recursos o cambiar de mundo: la receta se vuelve a pedir
    private IJeiRuntime runtime;
    private IRecipeLayoutDrawable<?> layout;
    private long lastTick;

    private LytJeiRecipe(ResourceLocation recipeId, IJeiRuntime runtime, IRecipeLayoutDrawable<?> layout) {
        this.recipeId = recipeId;
        this.runtime = runtime;
        this.layout = layout;
        Rect2i area = layout.getRectWithBorder();
        this.width = area.getWidth();
        this.height = area.getHeight();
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

    /** La receta de la sesión actual de JEI, o null si JEI no está cargado en este momento. */
    private IRecipeLayoutDrawable<?> current() {
        IJeiRuntime now = GuideJeiPlugin.runtime();
        if (now != runtime) {
            runtime = now;
            layout = now == null ? null : findLayout(now, recipeId).orElse(null);
        }
        return layout;
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
        return new LytRect(x, y, width, height);
    }

    @Override
    protected void onLayoutMoved(int deltaX, int deltaY) {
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
        // el rectángulo con borde empieza antes que la receta en sí
        int border = (recipe.getRectWithBorder().getWidth() - recipe.getRect().getWidth()) / 2;
        recipe.setPosition(bounds.x() + border, bounds.y() + border);
        try {
            // JEI solo rota los ítems de un tag al llamar a tick(); la guía no lo hace, así que va a 20 por segundo
            long now = Util.getMillis();
            if (now - lastTick >= 50) {
                lastTick = now;
                recipe.tick();
            }
            recipe.drawRecipe(context.guiGraphics(), -1, -1);
        } catch (IllegalStateException notReady) {
            // JEI aún no terminó de cargar (o ya se descargó): se dibuja en un fotograma posterior
        }
    }

    @Override
    public Optional<GuideTooltip> getTooltip(float x, float y) {
        IRecipeLayoutDrawable<?> recipe = current();
        if (recipe == null) {
            return Optional.empty();
        }
        try {
            return recipe.getItemStackUnderMouse((int) x, (int) y).map(ItemTooltip::new);
        } catch (IllegalStateException notReady) {
            return Optional.empty();
        }
    }
}
