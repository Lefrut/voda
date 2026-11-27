package com.m.vodovoz.domain.general.model.product

import com.m.vodovoz.common.model.BaseVodovozAction

sealed interface ProductCatalogResult {
    data class Products(val section: ProductsSectionModel) : ProductCatalogResult
    data class Redirect(val action: BaseVodovozAction) : ProductCatalogResult
}
