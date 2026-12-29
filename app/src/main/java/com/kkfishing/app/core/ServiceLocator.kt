package com.kkfishing.app.core

import android.content.Context
import com.kkfishing.app.data.local.TokenStore
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.remote.AuthApi
import com.kkfishing.app.data.remote.BookingApi
import com.kkfishing.app.data.remote.KategoriApi
import com.kkfishing.app.data.remote.KetersediaanApi
import com.kkfishing.app.data.remote.KeranjangApi
import com.kkfishing.app.data.remote.KolamApi
import com.kkfishing.app.data.remote.LaporanApi
import com.kkfishing.app.data.remote.PesananApi
import com.kkfishing.app.data.remote.ProdukApi
import com.kkfishing.app.data.remote.ProfileApi
import com.kkfishing.app.data.remote.SesiApi
import com.kkfishing.app.data.remote.StafApi
import com.kkfishing.app.data.remote.TransaksiApi
import com.kkfishing.app.data.repository.AuthRepository
import com.kkfishing.app.data.repository.BookingRepository
import com.kkfishing.app.data.repository.KategoriRepository
import com.kkfishing.app.data.repository.KetersediaanRepository
import com.kkfishing.app.data.repository.KeranjangRepository
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.data.repository.LaporanRepository
import com.kkfishing.app.data.repository.PesananRepository
import com.kkfishing.app.data.repository.ProdukRepository
import com.kkfishing.app.data.repository.ProfileRepository
import com.kkfishing.app.data.repository.SesiRepository
import com.kkfishing.app.data.repository.StafRepository
import com.kkfishing.app.data.repository.TransaksiRepository

// Satu tempat pembuatan dependency. UI/Compose hanya bicara ke ViewModel;
// ViewModel mengambil repository dari sini (bukan membuat Retrofit sendiri).
object ServiceLocator {

    private val retrofit get() = ApiClient.retrofit

    private val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    private val profileApi: ProfileApi by lazy { retrofit.create(ProfileApi::class.java) }
    private val kategoriApi: KategoriApi by lazy { retrofit.create(KategoriApi::class.java) }
    private val produkApi: ProdukApi by lazy { retrofit.create(ProdukApi::class.java) }
    private val keranjangApi: KeranjangApi by lazy { retrofit.create(KeranjangApi::class.java) }
    private val pesananApi: PesananApi by lazy { retrofit.create(PesananApi::class.java) }
    private val transaksiApi: TransaksiApi by lazy { retrofit.create(TransaksiApi::class.java) }
    private val bookingApi: BookingApi by lazy { retrofit.create(BookingApi::class.java) }
    private val kolamApi: KolamApi by lazy { retrofit.create(KolamApi::class.java) }
    private val stafApi: StafApi by lazy { retrofit.create(StafApi::class.java) }
    private val laporanApi: LaporanApi by lazy { retrofit.create(LaporanApi::class.java) }
    private val sesiApi: SesiApi by lazy { retrofit.create(SesiApi::class.java) }
    private val ketersediaanApi: KetersediaanApi by lazy { retrofit.create(KetersediaanApi::class.java) }

    fun authRepository(context: Context): AuthRepository =
        AuthRepository(authApi, profileApi, TokenStore.get(context))

    val kategoriRepository: KategoriRepository by lazy { KategoriRepository(kategoriApi) }
    val produkRepository: ProdukRepository by lazy { ProdukRepository(produkApi) }
    val keranjangRepository: KeranjangRepository by lazy { KeranjangRepository(keranjangApi) }
    val pesananRepository: PesananRepository by lazy { PesananRepository(pesananApi) }
    val transaksiRepository: TransaksiRepository by lazy { TransaksiRepository(transaksiApi) }
    val bookingRepository: BookingRepository by lazy { BookingRepository(bookingApi) }
    val kolamRepository: KolamRepository by lazy { KolamRepository(kolamApi) }
    val stafRepository: StafRepository by lazy { StafRepository(stafApi) }
    val laporanRepository: LaporanRepository by lazy { LaporanRepository(laporanApi) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(profileApi) }
    val sesiRepository: SesiRepository by lazy { SesiRepository(sesiApi) }
    val ketersediaanRepository: KetersediaanRepository by lazy { KetersediaanRepository(ketersediaanApi) }
}
