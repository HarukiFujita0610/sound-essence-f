package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.sss.shop.entity.Favorite;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;

/**
 * favoritesテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {

	/**
	 * 会員情報に該当するお気に入り情報を検索
	 * @param user 会員エンティティ
	 * @return お気に入りエンティティのリスト
	 */
	List<Favorite> findByUser(User user);

	/**
	 * 会員情報と商品情報に該当するお気に入り情報を検索
	 * @param user 会員エンティティ
	 * @param product 商品エンティティ
	 * @return お気に入りエンティティ
	 */
	Favorite findByUserAndProduct(User user, Product product);

}
