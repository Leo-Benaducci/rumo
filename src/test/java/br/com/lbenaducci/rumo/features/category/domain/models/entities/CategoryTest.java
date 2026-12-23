package br.com.lbenaducci.rumo.features.category.domain.models.entities;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CategoryTest {
  private static final CategoryId ID = CategoryId.generate();
  private static final CategoryName NAME = new CategoryName("Casa");
  private static final CategoryDescription DESCRIPTION = new CategoryDescription("Contas da casa");
  private static final Appearance APPEARANCE =
      new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK);

  @Nested
  class CreateDefault {
    @Test
    void shouldCreateWithDefaultId() {
      final Category result = Category.createDefault();
      assertThat(result.id()).isEqualTo(CategoryId.DEFAULT);
    }

    @Test
    void shouldCreateWithDefaultData() {
      final Category result = Category.createDefault();
      assertThat(result.name()).isEqualTo(CategoryName.DEFAULT);
      assertThat(result.description()).isNull();
      assertThat(result.appearance()).isEqualTo(Appearance.DEFAULT);
    }
  }

  @Nested
  class Restore {
    @Test
    void givenValidFieldsShouldKeepValues() {
      final Category result = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      assertThat(result.id()).isEqualTo(ID);
      assertThat(result.name()).isEqualTo(NAME);
      assertThat(result.description()).isEqualTo(DESCRIPTION);
      assertThat(result.appearance()).isEqualTo(APPEARANCE);
    }

    @Test
    void givenNullDescriptionShouldRestoreWithoutDescription() {
      final Category result = Category.restore(ID, NAME, null, APPEARANCE);
      assertThat(result.description()).isNull();
    }

    @Test
    void givenNullIdShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> Category.restore(null, NAME, DESCRIPTION, APPEARANCE))
          .withMessage("Category id cannot be null");
    }

    @Test
    void givenNullNameShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> Category.restore(ID, null, DESCRIPTION, APPEARANCE))
          .withMessage("Category name cannot be null");
    }

    @Test
    void givenNullAppearanceShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> Category.restore(ID, NAME, DESCRIPTION, null))
          .withMessage("Category appearance cannot be null");
    }
  }

  @Nested
  class Create {
    @Test
    void givenValidFieldsShouldKeepValues() {
      final Category result = Category.create(NAME, DESCRIPTION, APPEARANCE);
      assertThat(result.name()).isEqualTo(NAME);
      assertThat(result.description()).isEqualTo(DESCRIPTION);
      assertThat(result.appearance()).isEqualTo(APPEARANCE);
    }

    @Test
    void givenNullDescriptionShouldCreateWithoutDescription() {
      final Category result = Category.create(NAME, null, APPEARANCE);
      assertThat(result.description()).isNull();
    }

    @Test
    void givenNullNameShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> Category.create(null, DESCRIPTION, APPEARANCE))
          .withMessage("Category name cannot be null");
    }

    @Test
    void givenNullAppearanceShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> Category.create(NAME, DESCRIPTION, null))
          .withMessage("Category appearance cannot be null");
    }

    @Test
    void givenSameDataShouldGenerateDifferentIds() {
      final Category first = Category.create(NAME, DESCRIPTION, APPEARANCE);
      final Category second = Category.create(NAME, DESCRIPTION, APPEARANCE);
      assertThat(first.id()).isNotEqualTo(second.id());
    }
  }

  @Nested
  class Edit {
    private static final CategoryName NEW_NAME = new CategoryName("Mercado");
    private static final CategoryDescription NEW_DESCRIPTION =
        new CategoryDescription("Compras do mercado");

    @Test
    void givenValidFieldsShouldChangeEverythingExceptId() {
      final Category category = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      category.edit(NEW_NAME, NEW_DESCRIPTION, Appearance.DEFAULT);
      assertThat(category.id()).isEqualTo(ID);
      assertThat(category.name()).isEqualTo(NEW_NAME);
      assertThat(category.description()).isEqualTo(NEW_DESCRIPTION);
      assertThat(category.appearance()).isEqualTo(Appearance.DEFAULT);
    }

    @Test
    void givenNullDescriptionShouldRemoveDescription() {
      final Category category = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      category.edit(NAME, null, APPEARANCE);
      assertThat(category.description()).isNull();
    }

    @Test
    void givenNullNameShouldThrowExceptionAndKeepValues() {
      final Category category = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      assertThatNullPointerException()
          .isThrownBy(() -> category.edit(null, NEW_DESCRIPTION, Appearance.DEFAULT))
          .withMessage("Category name cannot be null");
      assertThat(category)
          .usingRecursiveComparison()
          .isEqualTo(Category.restore(ID, NAME, DESCRIPTION, APPEARANCE));
    }

    @Test
    void givenNullAppearanceShouldThrowExceptionAndKeepValues() {
      final Category category = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      assertThatNullPointerException()
          .isThrownBy(() -> category.edit(NEW_NAME, NEW_DESCRIPTION, null))
          .withMessage("Category appearance cannot be null");
      assertThat(category)
          .usingRecursiveComparison()
          .isEqualTo(Category.restore(ID, NAME, DESCRIPTION, APPEARANCE));
    }

    @Test
    void givenDefaultCategoryShouldThrowExceptionAndKeepValues() {
      final Category category = Category.createDefault();
      assertThatIllegalStateException()
          .isThrownBy(() -> category.edit(NEW_NAME, NEW_DESCRIPTION, APPEARANCE))
          .withMessage("Default category cannot be edited");
      assertThat(category).usingRecursiveComparison().isEqualTo(Category.createDefault());
    }
  }

  @Nested
  class IsDefault {
    @Test
    void givenDefaultCategoryShouldReturnTrue() {
      assertThat(Category.createDefault().isDefault()).isTrue();
    }

    @Test
    void givenDefaultIdWithDifferentDataShouldReturnTrue() {
      final Category category = Category.restore(CategoryId.DEFAULT, NAME, DESCRIPTION, APPEARANCE);
      assertThat(category.isDefault()).isTrue();
    }

    @Test
    void givenDifferentIdWithDefaultDataShouldReturnFalse() {
      final Category category =
          Category.restore(ID, CategoryName.DEFAULT, null, Appearance.DEFAULT);
      assertThat(category.isDefault()).isFalse();
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameIdWithDifferentDataShouldBeEqual() {
      final Category first = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      final Category second =
          Category.restore(ID, new CategoryName("Mercado"), null, Appearance.DEFAULT);
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void givenDifferentIdWithSameDataShouldNotBeEqual() {
      final Category first = Category.restore(ID, NAME, DESCRIPTION, APPEARANCE);
      final Category second =
          Category.restore(CategoryId.generate(), NAME, DESCRIPTION, APPEARANCE);
      assertThat(first).isNotEqualTo(second);
    }
  }
}
