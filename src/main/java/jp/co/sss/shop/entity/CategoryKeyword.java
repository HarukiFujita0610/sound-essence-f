package jp.co.sss.shop.entity;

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
 * カテゴリキーワードのエンティティクラス
 *
 * カテゴリごとに複数のキーワードを登録する1対多のテーブル。
 * イベント名・説明文からのカテゴリ自動判定に利用する。
 *
 * @author NOT_NULL
 */
@Entity
@Table(name = "category_keywords")
public class CategoryKeyword {

	/**
	 * キーワードID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "category_keywords_seq_gen")
	@SequenceGenerator(name = "category_keywords_seq_gen", sequenceName = "category_keywords_seq", allocationSize = 1)
	private Integer id;

	/**
	 * 紐づくカテゴリ
	 */
	@ManyToOne
	@JoinColumn(name = "category_id")
	private Category category;

	/**
	 * キーワード
	 */
	@Column(name = "keyword")
	private String keyword;

	/**
	 * コンストラクタ
	 */
	public CategoryKeyword() {
	}

	/**
	 * キーワードIDの取得
	 * @return キーワードID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * キーワードIDのセット
	 * @param id キーワードID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * カテゴリの取得
	 * @return カテゴリ
	 */
	public Category getCategory() {
		return category;
	}

	/**
	 * カテゴリのセット
	 * @param category カテゴリ
	 */
	public void setCategory(Category category) {
		this.category = category;
	}

	/**
	 * キーワードの取得
	 * @return キーワード
	 */
	public String getKeyword() {
		return keyword;
	}

	/**
	 * キーワードのセット
	 * @param keyword キーワード
	 */
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
}
