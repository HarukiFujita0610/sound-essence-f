package jp.co.sss.shop.controller.client.myproduct;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.ProductBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderProduct;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.UploadFileService;
import jp.co.sss.shop.util.Constant;

/**
 * My Product(購入済み商品の音源ダウンロード)機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientMyProductController {

	/**
	 * 注文情報　リポジトリ
	 */
	@Autowired
	OrderRepository orderRepository;

	/**
	 * 注文商品情報　リポジトリ(購入済み判定に利用)
	 */
	@Autowired
	OrderItemRepository orderItemRepository;

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ProductRepository productRepository;

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * Entity、Bean間のデータ生成、コピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * ファイルアップロードサービス
	 */
	@Autowired
	UploadFileService uploadFileService;

	/**
	 * My Product一覧画面(購入済み商品一覧)　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/myproduct/list" My Product一覧画面 表示
	 */
	@RequestMapping(path = "/client/myproduct/list", method = RequestMethod.GET)
	public String list(Model model) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// ログイン中の会員の注文履歴(新しい順)から、購入済み商品を重複なく抽出
		// (商品IDごとに、最新の注文IDも合わせて保持する)
		List<Order> orderList = orderRepository.findByUserOrderByInsertDateDescIdDesc(user);
		Map<Integer, Product> purchasedProductMap = new LinkedHashMap<>();
		Map<Integer, Integer> orderIdMap = new LinkedHashMap<>();
		for (Order order : orderList) {
			for (OrderProduct orderProduct : order.getOrderItemsList()) {
				Product product = orderProduct.getProduct();
				purchasedProductMap.putIfAbsent(product.getId(), product);
				orderIdMap.putIfAbsent(product.getId(), order.getId());
			}
		}

		// 商品エンティティのリストをBeanのリストに変換
		List<ProductBean> productBeanList = beanTools
				.copyEntityListToProductBeanList(new ArrayList<>(purchasedProductMap.values()));

		// Viewに渡す
		model.addAttribute("items", productBeanList);
		model.addAttribute("orderIdMap", orderIdMap);

		return "client/myproduct/list";
	}

	/**
	 * 購入済み商品の製品用音声ファイルをダウンロードする処理
	 * 未ログイン、または対象商品を購入していない会員からのリクエストの場合は
	 * 404を返す(存在有無を判別させないため、権限エラーと未購入時とで応答を統一)
	 *
	 * @param id 商品ID
	 * @return ダウンロード対象のファイル
	 */
	@Transactional
	@RequestMapping(path = "/client/myproduct/download/{id}", method = RequestMethod.GET)
	public ResponseEntity<Resource> download(@PathVariable Integer id) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		// ダウンロード対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null || product.getRetailSound() == null || product.getRetailSound().isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		// ログイン中の会員が、この商品を購入済みかどうかを確認(本人確認、IDOR対策)
		if (!orderItemRepository.existsByOrder_UserAndProduct(user, product)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		// AWS環境では、署名付きURLへリダイレクトする(ローカル環境ではnullが返り、下のストリーミング処理にフォールバックする)
		String downloadUrl = uploadFileService.getDownloadRedirectUrl(product.getRetailSound(), product.getRetailSound());
		if (downloadUrl != null) {
			// 総ダウンロード数をアトミックに1加算
			productRepository.incrementDownloadCount(product.getId());
			return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(downloadUrl)).build();
		}

		try {
			// 製品用音声ファイルを取得する(ローカル環境:ディスク、AWS環境:S3から取得)
			Resource resource = uploadFileService.loadAsResource(product.getRetailSound());
			if (resource == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}

			// 総ダウンロード数をアトミックに1加算
			productRepository.incrementDownloadCount(product.getId());

			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.header(HttpHeaders.CONTENT_DISPOSITION,
							"attachment; filename=\"" + product.getRetailSound() + "\"")
					.body(resource);
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
	}

}
