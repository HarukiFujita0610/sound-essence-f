package jp.co.sss.shop.controller.client.event;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.EventBean;
import jp.co.sss.shop.bean.ProductBean;
import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.repository.EventRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * イベント・コンペ情報 一覧・詳細表示機能(一般会員用)のコントローラクラス
 *
 * @author NOT_NULL
 */
@Controller
public class ClientEventShowController {

	/**
	 * おすすめ商品の表示件数上限
	 */
	private static final int RECOMMEND_ITEM_LIMIT = 4;

	/**
	 * イベント情報　リポジトリ
	 */
	@Autowired
	EventRepository eventRepository;

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ProductRepository productRepository;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * イベント一覧画面 表示処理
	 *
	 * 削除されておらず、開催中またはこれから開催されるイベントを、開催開始日の早い順に表示する。
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/event/list" イベント一覧画面
	 */
	@RequestMapping(path = "/client/event/list", method = { RequestMethod.GET, RequestMethod.POST })
	public String list(Model model) {

		// 未削除、かつ開催終了日が本日以降のイベントを取得
		List<Event> eventList = eventRepository.findVisibleEvents(Constant.NOT_DELETED, LocalDate.now());

		// エンティティのリストをBeanのリストに変換
		List<EventBean> eventBeanList = beanTools.copyEntityListToEventBeanList(eventList);

		model.addAttribute("events", eventBeanList);

		return "client/event/list";
	}

	/**
	 * イベント詳細画面 表示処理
	 *
	 * 終了済みのイベントも含めて表示する(削除済みは除く)。
	 * 紐づいたカテゴリに該当する商品を「おすすめ商品」として表示する。
	 *
	 * @param id イベントID
	 * @param model Viewとの値受渡し
	 * @return "client/event/detail" イベント詳細画面
	 */
	@RequestMapping(path = "/client/event/detail/{id}", method = { RequestMethod.GET, RequestMethod.POST })
	public String detail(@PathVariable Integer id, Model model) {

		// 対象のイベント情報を取得(削除済みは除く)
		Event event = eventRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (event == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// EventエンティティをEventBeanに変換
		EventBean eventBean = beanTools.copyEntityToEventBean(event);
		model.addAttribute("event", eventBean);

		// このイベントに紐づくカテゴリに属する商品を、新しい順に取得(おすすめ商品表示で利用)
		List<ProductBean> recommendedItemBeanList = new ArrayList<>();
		List<Integer> categoryIds = eventBean.getCategoryIds();
		if (categoryIds != null && !categoryIds.isEmpty()) {
			Page<Product> recommendedItemPage = productRepository.findByCategoryIdsForRecommend(
					Constant.NOT_DELETED, categoryIds, PageRequest.of(0, RECOMMEND_ITEM_LIMIT));
			recommendedItemBeanList = beanTools.copyEntityListToProductBeanList(recommendedItemPage.getContent());
		}
		model.addAttribute("recommendedItems", recommendedItemBeanList);

		return "client/event/detail";
	}
}
