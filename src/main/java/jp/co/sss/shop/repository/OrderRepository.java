package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.User;

/**
 * ordersテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface OrderRepository extends JpaRepository<Order, Integer> {

	/**
	 * 注文日付降順で注文情報すべてを検索(管理者機能で利用)
	 * @param pageable ページング情報
	 * @return 注文エンティティのページオブジェクト
	 */
	@Query("SELECT o FROM Order o ORDER BY o.insertDate DESC,o.id DESC")
	Page<Order> findAllOrderByInsertdateDescIdDesc(Pageable pageable);

	/**
	 * 会員情報に該当する注文情報を、注文日時の新しい順で検索(お客様向け注文履歴で利用)
	 * @param user 会員エンティティ
	 * @return 注文エンティティのリスト
	 */
	List<Order> findByUserOrderByInsertDateDescIdDesc(User user);

}
