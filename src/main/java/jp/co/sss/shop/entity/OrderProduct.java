package jp.co.sss.shop.entity;

import java.sql.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * 注文商品情報のエンティティクラス
 *
 * @author SystemShared
 */
@Entity
@Table(name = "order_product")
public class OrderProduct {

	/**
	 * 注文商品ID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orders_product_seq_gen")
	@SequenceGenerator(name = "orders_product_seq_gen", sequenceName = "orders_product_seq", allocationSize = 1)
	private Integer id;

	/**
	 * 注文ID
	 */
	@ManyToOne
	@JoinColumn(name = "order_id", referencedColumnName = "id")
	private Order order;

	/**
	 * 商品ID
	 */
	@ManyToOne
	@JoinColumn(name = "product_id", referencedColumnName = "id")
	private Product product;

	/**
	 * 価格
	 */
	@Column
	private Integer price;

	/**
	 * 登録日付
	 */
	@Column(insertable = false)
	private Date insertDate;

	/**
	 * 更新日付
	 */
	@Column(insertable = false)
	private Date updateDate;


    /**
	 * コンストラクタ
	 */
	public OrderProduct() {
	}

	/**
	 * 注文商品IDの取得
	 * @return 注文商品ID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * 注文商品IDのセット
	 * @param id 注文商品ID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * 注文エンティティの取得
	 * @return 注文エンティティ
	 */
	public Order getOrder() {
		return order;
	}

	/**
	 * 注文エンティティのセット
	 * @param order 注文エンティティ
	 */
	public void setOrder(Order order) {
		this.order = order;
	}

	/**
	 * 商品エンティティの取得
	 * @return 商品エンティティ
	 */
	public Product getProduct() {
		return product;
	}

	/**
	 * 商品エンティティのセット
	 * @param product 商品エンティティ
	 */
	public void setProduct(Product product) {
		this.product = product;
	}

	/**
	 * 価格の取得
	 * @return 価格
	 */
	public int getPrice() {
		return price;
	}

	/**
	 * 価格のセット
	 * @param price 価格
	 */
	public void setPrice(int price) {
		this.price = price;
	}

	/**
	 * 登録日付の取得
	 * @return 登録日付
	 */
	public Date getInsertDate() {
		return insertDate;
	}

	/**
	 * 登録日付のセット
	 * @param insertDate 登録日付
	 */
	public void setInsertDate(Date insertDate) {
		this.insertDate = insertDate;
	}

	/**
	 * 更新日付の取得
	 * @return 更新日付
	 */
	public Date getUpdateDate() {
		return updateDate;	
	}

	/**
	 * 更新日付のセット
	 * @param updateDate 更新日付
	 */
	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

}
