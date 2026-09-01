package jp.co.sss.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.sss.shop.entity.Carts;
import jp.co.sss.shop.entity.User;

/**
 * cartsテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface CartRepository extends JpaRepository<Carts, Integer> {

	/**
	 * 会員情報に該当するカート情報を検索
	 * @param user 会員エンティティ
	 * @return カートエンティティ
	 */
	Carts findByUser(User user);
}
