package jp.co.sss.shop.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.sss.shop.entity.Event;

/**
 * eventsテーブル用リポジトリ
 *
 * @author NOT_NULL
 */
public interface EventRepository extends JpaRepository<Event, Integer> {

	/**
	 * イベント情報を開催開始日順に取得(管理者機能の一覧で利用)
	 * @param deleteFlag 削除フラグ
	 * @param pageable ページング情報
	 * @return イベントエンティティのページオブジェクト
	 */
	@Query("SELECT e FROM Event e WHERE e.deleteFlag = :deleteFlag ORDER BY e.startDate DESC, e.id DESC")
	Page<Event> findByDeleteFlagOrderByStartDateDescPage(
			@Param(value = "deleteFlag") String deleteFlag, Pageable pageable);

	/**
	 * 未削除、かつ開催中またはこれから開催されるイベントを、開催開始日の早い順に取得(一般会員の一覧で利用)
	 * (開催終了日が本日以降のイベントを対象とする)
	 * @param deleteFlag 削除フラグ
	 * @param today 本日の日付
	 * @return イベントエンティティのリスト
	 */
	@Query("SELECT e FROM Event e WHERE e.deleteFlag = :deleteFlag AND e.endDate >= :today "
			+ "ORDER BY e.startDate ASC, e.id ASC")
	List<Event> findVisibleEvents(
			@Param(value = "deleteFlag") String deleteFlag, @Param(value = "today") LocalDate today);

	/**
	 * イベントIDと削除フラグを条件に検索(管理者機能で利用)
	 * @param id イベントID
	 * @param deleteFlag 削除フラグ
	 * @return イベントエンティティ
	 */
	Event findByIdAndDeleteFlag(Integer id, String deleteFlag);

	/**
	 * イベント名と削除フラグを条件に検索(EventValidatorで利用)
	 * @param name イベント名
	 * @param deleteFlag 削除フラグ
	 * @return イベントエンティティ
	 */
	Event findByNameAndDeleteFlag(String name, String deleteFlag);
}
