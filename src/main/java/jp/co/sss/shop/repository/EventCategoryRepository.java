package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.entity.EventCategory;

/**
 * event_categoriesテーブル用リポジトリ
 *
 * @author NOT_NULL
 */
public interface EventCategoryRepository extends JpaRepository<EventCategory, Integer> {

	/**
	 * 指定したイベントに紐づくカテゴリ紐付けを検索
	 * @param event イベントエンティティ
	 * @return イベントカテゴリエンティティのリスト
	 */
	List<EventCategory> findByEvent(Event event);
}
