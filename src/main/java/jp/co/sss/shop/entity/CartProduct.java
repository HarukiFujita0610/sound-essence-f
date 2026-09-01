package jp.co.sss.shop.entity;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * カート情報エンティティクラス
 * 
 * @author NOT_NULL <Fujita Haruki>
 */
@Entity
@Table(name = "cart_product")
public class CartProduct {

    /** 
     * カート商品ID 
     */
    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_product_seq_gen")
	@SequenceGenerator(name = "cart_product_seq_gen", sequenceName = "cart_product_seq", allocationSize = 1)
	private Integer id;

    /**
     * カートID
     */
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Carts cart;

    /**
     * 商品ID
     */
    @ManyToOne
    @JoinColumn
    private Product product;

	/**
	 * 登録日付
	 */
	@Column(insertable = false)
	private Date insertDate;

    /**
	 * コンストラクタ
	 */
	public CartProduct() {
	}

    /**
     * カート商品IDの取得
     * @return カート商品ID
     */
    public Integer getId() {
        return id;
    }

	/**
	 * カート商品IDのセット
	 * @param id カート商品ID
	 */
	public void setId(Integer id) {
		this.id = id;
	}    

    /**
     * カートエンティティの取得
     * @return カート商品ID
     */
    public Carts getCart() {
        return cart;
    }

	/**
	 * カートエンティティのセット
	 * @param id カート商品ID
	 */
	public void setCart(Carts cart) {
		this.cart = cart;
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
	 * @param id カート商品ID
	 */
	public void setProduct(Product product) {
		this.product = product;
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
    

}
