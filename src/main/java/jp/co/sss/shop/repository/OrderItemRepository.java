package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import jp.co.sss.shop.entity.OrderProduct;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;

/**
 * order_itemsテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface OrderItemRepository extends JpaRepository<OrderProduct, Integer> {

	/**
	 * 商品ごとの注文された数(売れ筋順ソートで利用)を集計
	 * 戻り値の各要素は [商品ID(Integer), 注文された数(Long)]
	 *
	 * @return 商品IDと注文数の組のリスト
	 */
	@Query("SELECT op.product.id, COUNT(op) FROM OrderProduct op GROUP BY op.product.id")
	List<Object[]> countByProductGroupByProductId();

	/**
	 * 指定した会員が、指定した商品を購入済みかどうかを判定
	 *
	 * @param user 会員エンティティ
	 * @param product 商品エンティティ
	 * @return 購入済みの場合true
	 */
	boolean existsByOrder_UserAndProduct(User user, Product product);

}
