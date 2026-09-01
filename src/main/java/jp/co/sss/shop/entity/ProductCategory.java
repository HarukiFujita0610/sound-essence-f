package jp.co.sss.shop.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * 商品とカテゴリ紐づけのエンティティクラス
 * 
 * @author NOT_NULL <Fujita Haruki>
 */
@Entity
@Table(name = "product_categories")
public class ProductCategory {

    /**
     * 商品カテゴリの紐づけID
     */
    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_categories_seq_gen")
	@SequenceGenerator(name = "product_categories_seq_gen", sequenceName = "product_categories_seq", allocationSize = 1)
	private Integer id;

    /**
     * 商品のエンティティ
     */
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    /**
     * カテゴリのエンティティ
     */
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

	/**
	 * コンストラクタ
	 */
	public ProductCategory() {
	}

    /**
	 * 紐づけIDの取得
	 * @return 商品ID
	 */
    public Integer getId() {
        return id;
    }

    /**
	 * 紐づけIDのセット
	 * @return 商品ID
	 */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
	 * 商品エンティティの取得
	 * @return 商品ID
	 */
    public Product getProduct() {
        return product;
    }

     /**
	 * 商品エンティティのセット
	 * @return 商品ID
	 */
    public void setProduct(Product product) {
        this.product = product;
    }

     /**
	 * カテゴリエンティティの取得
	 * @return 商品ID
	 */
    public Category getCategory() {
        return category;
    }

     /**
	 * カテゴリエンティティのセット
	 * @return 商品ID
	 */
    public void setCategory(Category category) {
        this.category = category;
    }
    

}
