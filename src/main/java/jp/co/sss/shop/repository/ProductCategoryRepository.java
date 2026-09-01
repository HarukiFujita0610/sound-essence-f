package jp.co.sss.shop.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.ProductCategory;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Integer> {

    /**
     * 指定した商品に紐づくカテゴリ紐付けを検索
     * @param product 商品エンティティ
     * @return 商品カテゴリエンティティのリスト
     */
    List<ProductCategory> findByProduct(Product product);
}