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
 * カート情報のエンティティクラス
 * 
 * @author NOT_NULL <Fujita Haruki>
 */
@Entity
@Table(name = "carts")
public class Carts {

    /** 
     * カートID 
     */
    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_seq_gen")
	@SequenceGenerator(name = "cart_seq_gen", sequenceName = "carts_seq", allocationSize = 1)
	private Integer id;

    /**
     * 会員情報エンティティ
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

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
	public Carts() {
	}

    /**
     * カートIDの取得
     * @return カートID
     */
    public Integer getId() {
        return id;  
    }

    /**
     * カートIDのセット
     * @param id カートID
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 会員情報エンティティの取得
     * @return 会員情報エンティティ
     */
    public User getUser() {
        return user;
    }
    
    /**
     * 会員情報エンティティのセット
     * @param user 会員情報エンティティ
     */
    public void setUser(User user) {
        this.user = user;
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
