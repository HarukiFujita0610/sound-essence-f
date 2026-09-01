package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.sss.shop.entity.Carts;
import jp.co.sss.shop.entity.CartProduct;
import jp.co.sss.shop.entity.Product;

/**
 * cart_productテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface CartProductRepository extends JpaRepository<CartProduct, Integer> {

	/**
	 * カート情報に該当するカート商品情報を検索
	 * @param cart カートエンティティ
	 * @return カート商品エンティティのリスト
	 */
	List<CartProduct> findByCart(Carts cart);

	/**
	 * カート情報と商品情報に該当するカート商品情報を検索(重複登録判定、削除対象特定に利用)
	 * @param cart カートエンティティ
	 * @param product 商品エンティティ
	 * @return カート商品エンティティのリスト
	 */
	List<CartProduct> findByCartAndProduct(Carts cart, Product product);
}
