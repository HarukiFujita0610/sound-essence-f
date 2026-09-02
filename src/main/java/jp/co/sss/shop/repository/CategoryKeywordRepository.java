package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.CategoryKeyword;

/**
 * category_keywordsテーブル用リポジトリ
 *
 * @author NOT_NULL
 */
public interface CategoryKeywordRepository extends JpaRepository<CategoryKeyword, Integer> {

	/**
	 * 指定したカテゴリに紐づくキーワードを検索(登録内容の表示・変更時の洗い替えで利用)
	 * @param category カテゴリエンティティ
	 * @return カテゴリキーワードエンティティのリスト
	 */
	List<CategoryKeyword> findByCategory(Category category);
}
