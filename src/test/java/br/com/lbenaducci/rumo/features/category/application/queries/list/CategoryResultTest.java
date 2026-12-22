package br.com.lbenaducci.rumo.features.category.application.queries.list;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import org.junit.jupiter.api.Test;

class CategoryResultTest {
  private static final CategoryId ID = CategoryId.generate();
  private static final String NAME = "Casa";
  private static final Appearance APPEARANCE =
      new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK);

  @Test
  void givenCategoryShouldCopyAllFields() {
    final String description = "Contas da casa";
    final Category category =
        Category.restore(
            ID, new CategoryName(NAME), new CategoryDescription(description), APPEARANCE);
    final CategoryResult result = new CategoryResult(category);
    assertThat(result.id()).isEqualTo(ID.value());
    assertThat(result.name()).isEqualTo(NAME);
    assertThat(result.description()).isEqualTo(description);
    assertThat(result.icon()).isEqualTo(Icon.ELLIPSIS);
    assertThat(result.color()).isEqualTo(Color.GRAY);
    assertThat(result.saturation()).isEqualTo(Saturation.VIVID);
    assertThat(result.brightness()).isEqualTo(Brightness.DARK);
  }

  @Test
  void givenCategoryWithoutDescriptionShouldHaveNullDescription() {
    final Category category = Category.restore(ID, new CategoryName(NAME), null, APPEARANCE);
    final CategoryResult result = new CategoryResult(category);
    assertThat(result.description()).isNull();
  }
}
