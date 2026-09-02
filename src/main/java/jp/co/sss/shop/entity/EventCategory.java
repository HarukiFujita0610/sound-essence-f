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
 * イベントとカテゴリ紐づけのエンティティクラス
 *
 * @author NOT_NULL
 */
@Entity
@Table(name = "event_categories")
public class EventCategory {

	/**
	 * イベントカテゴリの紐づけID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "events_categories_seq_gen")
	@SequenceGenerator(name = "events_categories_seq_gen", sequenceName = "events_categories_seq", allocationSize = 1)
	private Integer id;

	/**
	 * イベントのエンティティ
	 */
	@ManyToOne
	@JoinColumn(name = "event_id")
	private Event event;

	/**
	 * カテゴリのエンティティ
	 */
	@ManyToOne
	@JoinColumn(name = "category_id")
	private Category category;

	/**
	 * コンストラクタ
	 */
	public EventCategory() {
	}

	/**
	 * 紐づけIDの取得
	 * @return 紐づけID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * 紐づけIDのセット
	 * @param id 紐づけID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * イベントエンティティの取得
	 * @return イベントエンティティ
	 */
	public Event getEvent() {
		return event;
	}

	/**
	 * イベントエンティティのセット
	 * @param event イベントエンティティ
	 */
	public void setEvent(Event event) {
		this.event = event;
	}

	/**
	 * カテゴリエンティティの取得
	 * @return カテゴリエンティティ
	 */
	public Category getCategory() {
		return category;
	}

	/**
	 * カテゴリエンティティのセット
	 * @param category カテゴリエンティティ
	 */
	public void setCategory(Category category) {
		this.category = category;
	}
}
