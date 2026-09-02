package jp.co.sss.shop.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;

import jp.co.sss.shop.annotation.EventCheck;
import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.repository.EventRepository;
import jp.co.sss.shop.util.Constant;

/**
 * イベント名の重複登録検証クラス
 *
 * @author NOT_NULL
 */
public class EventValidator implements ConstraintValidator<EventCheck, Object> {

	/**
	 * イベント名のフィールド名
	 */
	private String name;

	/**
	 * イベントIDのフィールド名
	 */
	private String id;

	/**
	 * イベント情報レポジトリ
	 */
	@Autowired
	EventRepository eventRepository;

	/**
	 * 初期化処理
	 *
	 * @param annotation イベントチェックのアノテーション
	 */
	@Override
	public void initialize(EventCheck annotation) {
		this.name = annotation.fieldName();
		this.id = annotation.fieldId();
	}

	/**
	 * 入力値チェック処理
	 *
	 * @param value チェック対象
	 * @param context バリデーションコンテキスト
	 * @return true:エラーなし false:エラーあり
	 */
	@Override
	public boolean isValid(Object value, ConstraintValidatorContext context) {
		BeanWrapper beanWrapper = new BeanWrapperImpl(value);
		String nameProp = (String) beanWrapper.getPropertyValue(this.name);
		Integer idProp = (Integer) beanWrapper.getPropertyValue(this.id);

		if (nameProp == null) {
			// 未入力の場合は、@NotBlank側でチェックするため、ここでは有効扱い
			return true;
		}

		Event sameNameEvent = eventRepository.findByNameAndDeleteFlag(nameProp, Constant.NOT_DELETED);

		if (sameNameEvent == null) {
			// 同名のイベントが存在しない場合は、有効
			return true;
		}

		// 同名のイベントが変更対象自身の場合は、有効
		return idProp != null && idProp.equals(sameNameEvent.getId());
	}
}
