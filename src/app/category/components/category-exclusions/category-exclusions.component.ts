import {Component} from '@angular/core';
import {CategoryHttpService} from "../../service/category-http.service";
import {map} from "rxjs";
import {FilterService} from "../../../shared/services/filter.service";
import {Category} from "../../../positions/model/Category";

interface CategoryCheckbox {
  tag: string;
  checked: boolean;
  subCategories?: CategoryCheckbox[];
}

@Component({
  selector: 'app-category-exclusions',
  templateUrl: './category-exclusions.component.html',
  styleUrls: ['./category-exclusions.component.scss']
})
export class CategoryExclusionsComponent {
  categories: CategoryCheckbox[] = [];
  checkedCategories: string[] = [];

  constructor(categoryHttpService: CategoryHttpService,
              private filterService: FilterService) {
    categoryHttpService.getCategories().pipe(
      map(categories => categories.map(category => this.createCategoryCheckbox(category)))
    ).subscribe(categories => this.categories = categories);
  }

  createCategoryCheckbox(category: Category): CategoryCheckbox {
    return {
      tag: category.tag,
      checked: false,
      subCategories: category.subCategories?.map(subCategory => this.createCategoryCheckbox(
        {tag: subCategory, subCategories: [], color:'gray'})) || []
    };
  }

  onCheckboxChange(category: CategoryCheckbox, isChecked: boolean) {
    category.subCategories?.forEach(subCategory => subCategory.checked = isChecked);
    this.updateCheckedCategories();
    this.filterService.changeExcludedCategories(this.checkedCategories);
  }

  updateCheckedCategories() {
    this.checkedCategories = this.categories
      .flatMap(category => category.subCategories || [])
      .filter(subCategory => subCategory.checked)
      .map(subCategory => subCategory.tag);
  }
}
