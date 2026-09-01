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
 * お気に入り商品のエンティティクラス
 * 
 * @author NOT_NULL <Fujita Haruki>
 */
@Entity
@Table(name = "favorites")
public class Favorite {

    /**
     * お気に入り商品のID
     */
    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "favorite_seq_gen")
	@SequenceGenerator(name = "favorite_seq_gen", sequenceName = "favorite_seq", allocationSize = 1)
	private Integer id;

    /**
     * 会員情報のエンティティ
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * 商品のエンティティ
     */
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    /**
	 * 登録日付
	 */
	@Column(insertable = false, updatable = false)
	private Date insertDate;

    /**
	 * お気に入りIDの取得
	 * @return お気に入りID
	 */
    public Integer getId() {
        return id;
    }

    /**
	 * お気に入りIDのセット
	 * @return お気に入りID
	 */
    public void setId(Integer id) {
        this.id = id;
    }

     /**
	 * 会員情報エンティティの取得
	 * @return 会員エンティティ
	 */
    public User getUser() {
        return user;
    }

    /**
	 * 会員情報エンティティのセット
	 * @return 会員エンティティ
	 */
    public void setUser(User user) {
        this.user = user;
    }

     /**
	 * 商品情報エンティティの取得
	 * @return 会員エンティティ
	 */
    public Product getProduct() {
        return product;
    }
    
    /**
	 * 商品情報エンティティの取得
	 * @return 会員エンティティ
	 */
    public void setProduct(Product product) {
        this.product = product;
    }

     /**
	 * 登録日付の取得
	 * @return 会員エンティティ
	 */
    public Date getInsertDate() {
        return insertDate;
    }

     /**
	 * 登録日付のセット
	 * @return 会員エンティティ
	 */
    public void setInsertDate(Date insertDate) {
        this.insertDate = insertDate;
    }


    
}
