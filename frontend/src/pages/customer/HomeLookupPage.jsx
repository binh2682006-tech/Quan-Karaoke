import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import CustomerLayout from '../../components/layout/CustomerLayout.jsx'
import { SkeletonRoomGrid } from '../../components/common/Skeleton.jsx'
import { getTraCuu } from '../../api/publicApi.js'
import {
  Search,
  ArrowRight,
  ChevronLeft,
  ChevronRight,
  CalendarDays,
  GlassWater,
  DoorOpen,
  Sparkles,
  Users,
  Crown,
  Tag,
  UtensilsCrossed,
  Clock,
  RefreshCw,
  AlertCircle,
  X,
} from 'lucide-react'

const HERO_SLIDES = [
  {
    image: '/banners/hero-01-welcome.jpg',
    eyebrow: 'KHÔNG GIAN ÂM NHẠC HIỆN ĐẠI',
    titleLead: 'Chào Mừng Tới',
    titleAccent: 'Xuân Huy',
    desc: 'Hệ thống 10 phòng hát từ ấm cúng đến VIP âm thanh chuẩn sân khấu — đặt phòng và gọi món trong vài giây.',
    ctaText: 'Đặt phòng ngay',
    ctaTo: '/khach-dat-phong',
  },
  {
    image: '/banners/hero-02-discount.jpg',
    eyebrow: 'ƯU ĐÃI GIỜ VÀNG BUỔI TRƯA',
    titleLead: 'Giờ Vàng',
    titleAccent: 'Buổi Trưa',
    desc: 'Ưu đãi giờ vàng buổi trưa (-10%) cùng chính sách tính giờ minh bạch theo mốc 15 phút.',
    ctaText: 'Xem bảng giá',
    ctaTo: '#tra-cuu',
  },
  {
    image: '/banners/hero-03-group.jpg',
    eyebrow: 'TIỆC SINH NHẬT & HỌP MẶT',
    titleLead: 'Ưu Đãi',
    titleAccent: 'Nhóm Đông',
    desc: 'Phòng Lớn & VIP cho 15–25 khách, ưu đãi sinh nhật (-50.000đ) và nhóm đông trên 10 khách (-80.000đ).',
    ctaText: 'Đặt phòng nhóm',
    ctaTo: '/khach-dat-phong?type=Lớn',
  },
  {
    image: '/banners/hero-04-combo.jpg',
    eyebrow: 'PHỤC VỤ TẬN PHÒNG',
    titleLead: 'Combo Đồ Ăn',
    titleAccent: '& Thức Uống',
    desc: 'Khoai tây chiên, trái cây tươi, bia lạnh và trà đào cam sả — gọi nhanh qua mã phiên phòng ngay trên điện thoại.',
    ctaText: 'Gọi dịch vụ ngay',
    ctaTo: '/khach-goi-dich-vu',
  },
  {
    image: '/banners/hero-05-member.jpg',
    eyebrow: 'CHƯƠNG TRÌNH THÀNH VIÊN',
    titleLead: 'Tích Điểm',
    titleAccent: 'Lên Hạng',
    desc: 'Tự động nâng hạng từ Thường → Bạc (-5%) → Vàng (-10%) sau mỗi lần thanh toán hóa đơn.',
    ctaText: 'Xem quyền lợi',
    ctaTo: '/khach-lich-su',
  },
]

const HERO_INTERVAL = 3000
const SWIPE_THRESHOLD = 40

const TABS = [
  { key: 'rooms', label: 'Danh sách phòng' },
  { key: 'prices', label: 'Bảng giá khung giờ' },
  { key: 'menu', label: 'Thực đơn dịch vụ' },
]

const STATUS_META = {
  'Trống': { dot: 'dot-trong', badge: 'badge-success' },
  'Đang hát': { dot: 'dot-dang-hat', badge: 'badge-singing' },
  'Đang dọn': { dot: 'dot-dang-don', badge: 'badge-warning' },
  'Bảo trì': { dot: 'dot-bao-tri', badge: 'badge-info' },
}

const DOT_BY_STATUS = {
  'Trống': 'dot-trong',
  'Đang hát': 'dot-dang-hat',
  'Đang dọn': 'dot-dang-don',
}

function fmtMoney(value) {
  if (value == null) return '—'
  return `${Number(value).toLocaleString('vi-VN')} đ`
}

function fmtGiaGio(value) {
  if (value == null) return '—'
  return `${Math.round(Number(value) / 1000)}k/h`
}

function includesText(value, kw) {
  return (value || '').toLowerCase().includes(kw)
}

function StatusBadge({ status }) {
  const meta = STATUS_META[status] || { badge: 'badge-info' }
  return <span className={`badge ${meta.badge}`}>{status}</span>
}

export default function HomeLookupPage() {
  const [catalog, setCatalog] = useState(null)
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState('')
  const [keyword, setKeyword] = useState('')
  const [activeTab, setActiveTab] = useState('rooms')
  const [activeCategory, setActiveCategory] = useState('ALL')
  const [selectedRoom, setSelectedRoom] = useState('P01')
  const [slideIdx, setSlideIdx] = useState(0)
  const [heroPaused, setHeroPaused] = useState(false)
  const [heroNonce, setHeroNonce] = useState(0)

  const lookupRef = useRef(null)
  const heroRef = useRef(null)
  const touchStartX = useRef(null)

  const goToSlide = useCallback((index) => {
    const total = HERO_SLIDES.length
    setSlideIdx(((index % total) + total) % total)
  }, [])

  const goNextSlide = useCallback(() => {
    setSlideIdx((i) => (i + 1) % HERO_SLIDES.length)
  }, [])

  const goPrevSlide = useCallback(() => {
    setSlideIdx((i) => (i - 1 + HERO_SLIDES.length) % HERO_SLIDES.length)
  }, [])

  // Đặt lại bộ đếm 3 giây mỗi khi người dùng bấm mũi tên, dot, phím hoặc vuốt.
  const resetHeroTimer = useCallback(() => setHeroNonce((n) => n + 1), [])

  const loadCatalog = useCallback(async (silent = false) => {
    if (!silent) setLoading(true)
    else setRefreshing(true)
    try {
      const data = await getTraCuu()
      setCatalog(data)
      setError('')
    } catch (err) {
      if (!silent) {
        setError(err?.response?.data?.message || 'Không tải được dữ liệu tra cứu. Vui lòng thử lại.')
      }
    } finally {
      if (!silent) setLoading(false)
      else setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    loadCatalog()
    const timer = setInterval(() => loadCatalog(true), 8000)
    const onRealtime = () => loadCatalog(true)
    window.addEventListener('realtime:refresh', onRealtime)
    return () => {
      clearInterval(timer)
      window.removeEventListener('realtime:refresh', onRealtime)
    }
  }, [loadCatalog])

  // Hero tự xoay 3 giây. Mỗi khi đổi slide, tạm dừng hoặc bấm thủ công thì bộ đếm đặt lại.
  useEffect(() => {
    if (heroPaused) return undefined
    const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    if (reduceMotion) return undefined
    const timer = window.setTimeout(goNextSlide, HERO_INTERVAL)
    return () => window.clearTimeout(timer)
  }, [slideIdx, heroPaused, heroNonce, goNextSlide])

  // Preload ảnh slide kế tiếp để không nhấp nháy trắng khi chuyển.
  useEffect(() => {
    const next = HERO_SLIDES[(slideIdx + 1) % HERO_SLIDES.length]
    if (!next?.image) return
    const img = new Image()
    img.src = next.image
  }, [slideIdx])

  function handleHeroFocus(e) {
    if (e.target?.matches?.(':focus-visible')) setHeroPaused(true)
  }

  function handleHeroBlur(e) {
    if (!e.currentTarget.contains(e.relatedTarget)) setHeroPaused(false)
  }

  function handleHeroKeyDown(e) {
    if (e.key === 'ArrowRight') {
      goNextSlide()
      resetHeroTimer()
    } else if (e.key === 'ArrowLeft') {
      goPrevSlide()
      resetHeroTimer()
    }
  }

  function handleTouchStart(e) {
    touchStartX.current = e.touches?.[0]?.clientX ?? null
  }

  function handleTouchEnd(e) {
    if (touchStartX.current == null) return
    const endX = e.changedTouches?.[0]?.clientX ?? touchStartX.current
    const delta = endX - touchStartX.current
    touchStartX.current = null
    if (Math.abs(delta) < SWIPE_THRESHOLD) return
    if (delta < 0) goNextSlide()
    else goPrevSlide()
    resetHeroTimer()
  }

  const kw = keyword.trim().toLowerCase()
  const rooms = catalog?.danhSachPhong || []
  const priceTable = catalog?.bangGiaKhungGio || []
  const services = catalog?.thucDonDichVu || []
  const stats = catalog?.thongKeNhanh || { soPhongTrong: 0, soPhongDangHat: 0, tongSoPhong: 0, soMonDangBan: 0 }

  const roomCountByType = useMemo(() => {
    const map = {}
    for (const r of rooms) {
      const key = (r.tenLoaiPhong || '').toLowerCase()
      map[key] = (map[key] || 0) + 1
    }
    return map
  }, [rooms])

  const categories = useMemo(
    () => [
      { id: 'Nhỏ', label: 'Phòng Nhỏ', count: `${roomCountByType['nhỏ'] || 0} phòng`, icon: DoorOpen, tab: 'rooms' },
      { id: 'Thường', label: 'Phòng Thường', count: `${roomCountByType['thường'] || 0} phòng`, icon: Users, tab: 'rooms' },
      { id: 'Lớn', label: 'Phòng Lớn', count: `${roomCountByType['lớn'] || 0} phòng`, icon: Sparkles, tab: 'rooms' },
      { id: 'VIP', label: 'Phòng VIP', count: `${roomCountByType['vip'] || 0} phòng`, icon: Crown, tab: 'rooms' },
      { id: 'PRICES', label: 'Bảng giá giờ', count: `${priceTable.length} loại phòng`, icon: Tag, tab: 'prices' },
      { id: 'MENU', label: 'Thực đơn', count: `${stats.soMonDangBan} món đang bán`, icon: UtensilsCrossed, tab: 'menu' },
    ],
    [roomCountByType, priceTable.length, stats.soMonDangBan],
  )

  const filteredRooms = useMemo(
    () =>
      rooms.filter((r) => {
        const matchCat =
          activeCategory === 'ALL' ||
          activeCategory === 'PRICES' ||
          activeCategory === 'MENU' ||
          (r.tenLoaiPhong || '').toLowerCase() === activeCategory.toLowerCase()
        const matchKw =
          !kw ||
          includesText(r.maPhong, kw) ||
          includesText(r.tenPhong, kw) ||
          includesText(r.tenLoaiPhong, kw) ||
          includesText(r.trangThai, kw)
        return matchCat && matchKw
      }),
    [rooms, activeCategory, kw],
  )

  const filteredPrices = useMemo(
    () => priceTable.filter((p) => !kw || includesText(p.tenLoaiPhong, kw)),
    [priceTable, kw],
  )

  const filteredServices = useMemo(
    () => services.filter((s) => !kw || includesText(s.tenDichVu, kw) || includesText(s.tenNhomDV, kw)),
    [services, kw],
  )

  const activeRoom = filteredRooms.find((r) => r.maPhong === selectedRoom) || filteredRooms[0]
  const slide = HERO_SLIDES[slideIdx]

  function scrollToLookup() {
    lookupRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }

  function handleSearchSubmit(e) {
    e.preventDefault()
    scrollToLookup()
  }

  function handlePickCategory(cat) {
    if (cat.tab === 'prices') {
      setActiveCategory('PRICES')
      setActiveTab('prices')
    } else if (cat.tab === 'menu') {
      setActiveCategory('MENU')
      setActiveTab('menu')
    } else {
      const nextCat = activeCategory === cat.id ? 'ALL' : cat.id
      setActiveCategory(nextCat)
      setActiveTab('rooms')
    }
    scrollToLookup()
  }

  function handleResetFilters() {
    setKeyword('')
    setActiveCategory('ALL')
  }

  return (
    <CustomerLayout fullBleed>
      {/* FULL-BLEED COSMIC HERO SHOWCASE — 5 BANNER XOAY 3 GIÂY */}
      <section
        ref={heroRef}
        className="hero-showcase hero-showcase--carousel"
        aria-label="Giới thiệu Karaoke Xuân Huy"
        aria-roledescription="carousel"
        onMouseEnter={() => setHeroPaused(true)}
        onMouseLeave={() => setHeroPaused(false)}
        onFocusCapture={handleHeroFocus}
        onBlurCapture={handleHeroBlur}
        onKeyDown={handleHeroKeyDown}
        onTouchStart={handleTouchStart}
        onTouchEnd={handleTouchEnd}
      >
        <div className="hero-slides" aria-hidden="true">
          {HERO_SLIDES.map((s, idx) => (
            <img
              key={s.image}
              src={s.image}
              alt=""
              className={`hero-slide-img ${idx === slideIdx ? 'active' : ''}`}
              draggable="false"
              loading={idx === 0 ? 'eager' : 'lazy'}
              fetchPriority={idx === 0 ? 'high' : 'low'}
            />
          ))}
          <div className="hero-scrim" />
        </div>

        <div className="hero-showcase-content" key={slideIdx}>
          <div className="hero-eyebrow">{slide.eyebrow}</div>
          <h1 className="hero-showcase-title">
            {slide.titleLead}{' '}
            <span className="hero-accent">{slide.titleAccent}</span>
          </h1>
          <p className="hero-showcase-desc">{slide.desc}</p>

          {slide.ctaTo.startsWith('#') ? (
            <button
              type="button"
              className="hero-showcase-cta"
              style={{ border: 'none', cursor: 'pointer', fontFamily: 'inherit' }}
              onClick={() => {
                setActiveTab('prices')
                setActiveCategory('PRICES')
                scrollToLookup()
              }}
            >
              <span>{slide.ctaText}</span>
              <ArrowRight size={16} strokeWidth={2} />
            </button>
          ) : (
            <Link to={slide.ctaTo} className="hero-showcase-cta">
              <span>{slide.ctaText}</span>
              <ArrowRight size={16} strokeWidth={2} />
            </Link>
          )}

          <div className="hero-trust-row">
            <span className="hero-trust-item">
              <DoorOpen size={14} strokeWidth={1.75} />
              <span>{stats.tongSoPhong} Phòng hát</span>
            </span>
            <span className="hero-trust-item">
              <span className="status-dot dot-trong"></span>
              <span>{stats.soPhongTrong} Phòng đang trống</span>
            </span>
            <span className="hero-trust-item">
              <GlassWater size={14} strokeWidth={1.75} />
              <span>{stats.soMonDangBan} Món phục vụ</span>
            </span>
            <span className="hero-trust-item">
              <Clock size={14} strokeWidth={1.75} />
              <span>Làm tròn 15 phút</span>
            </span>
          </div>
        </div>

        <button
          type="button"
          className="hero-arrow hero-arrow--prev"
          aria-label="Banner trước"
          onClick={() => {
            goPrevSlide()
            resetHeroTimer()
          }}
        >
          <ChevronLeft size={18} strokeWidth={2} />
        </button>
        <button
          type="button"
          className="hero-arrow hero-arrow--next"
          aria-label="Banner tiếp theo"
          onClick={() => {
            goNextSlide()
            resetHeroTimer()
          }}
        >
          <ChevronRight size={18} strokeWidth={2} />
        </button>

        <div className="hero-dots" role="tablist" aria-label="Chọn banner">
          {HERO_SLIDES.map((s, idx) => (
            <button
              key={s.image}
              type="button"
              role="tab"
              aria-selected={idx === slideIdx}
              aria-label={`Banner ${idx + 1}: ${s.titleLead} ${s.titleAccent}`}
              className={`hero-dot ${idx === slideIdx ? 'active' : ''}`}
              onClick={() => {
                goToSlide(idx)
                resetHeroTimer()
              }}
            >
              {idx === slideIdx && (
                <span
                  key={`${slideIdx}-${heroNonce}-${heroPaused ? 'pause' : 'run'}`}
                  className={`hero-dot-progress ${heroPaused ? 'paused' : ''}`}
                />
              )}
            </button>
          ))}
        </div>
      </section>

      {/* UNIFIED SEARCH BAR PILL */}
      <div className="showcase-search-wrap">
        <form className="showcase-search" onSubmit={handleSearchSubmit}>
          <Search size={17} strokeWidth={1.75} className="showcase-search-icon" />
          <input
            type="text"
            placeholder="Tìm phòng, loại phòng hoặc món ăn..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            aria-label="Tìm phòng hoặc thực đơn"
          />
          <button type="submit" className="showcase-search-btn">
            <span>Tìm kiếm</span>
            <ArrowRight size={14} strokeWidth={2} />
          </button>
        </form>
      </div>

      {/* MINIMALIST CATEGORY STRIP */}
      <div className="category-strip" aria-label="Danh mục nhanh">
        {categories.map((cat) => {
          const Icon = cat.icon
          const isActive =
            (cat.tab === 'prices' && activeTab === 'prices') ||
            (cat.tab === 'menu' && activeTab === 'menu') ||
            (cat.tab === 'rooms' && activeTab === 'rooms' && activeCategory === cat.id)
          return (
            <button
              key={cat.id}
              type="button"
              className={`category-tile ${isActive ? 'active' : ''}`}
              onClick={() => handlePickCategory(cat)}
            >
              <span className="category-tile-icon">
                <Icon size={18} strokeWidth={1.75} />
              </span>
              <span className="category-tile-name">{cat.label}</span>
              <span className="category-tile-count">{cat.count}</span>
            </button>
          )
        })}
      </div>

      {/* CLEAN LOOKUP WORKSPACE */}
      <div className="showcase-container" id="tra-cuu" ref={lookupRef}>
        <section className="card">
          <div className="card-header" style={{ alignItems: 'center' }}>
            <div className="tab-bar" style={{ marginBottom: 0, borderBottom: 'none' }}>
              {TABS.map((t) => (
                <button
                  key={t.key}
                  type="button"
                  className={`tab-btn ${activeTab === t.key ? 'active' : ''}`}
                  onClick={() => {
                    setActiveTab(t.key)
                    if (t.key === 'rooms' && (activeCategory === 'PRICES' || activeCategory === 'MENU')) {
                      setActiveCategory('ALL')
                    }
                  }}
                >
                  {t.key === 'rooms' ? `Danh sách phòng (${filteredRooms.length})` : t.label}
                </button>
              ))}
            </div>

            <div className="btn-group">
              {(keyword || (activeCategory !== 'ALL' && activeTab === 'rooms')) && (
                <button type="button" className="btn btn-outline btn-sm btn-pill" onClick={handleResetFilters}>
                  <X size={13} strokeWidth={1.75} />
                  <span>Bỏ lọc</span>
                </button>
              )}
              <button
                type="button"
                className="btn btn-outline btn-sm btn-pill"
                onClick={() => loadCatalog(true)}
                disabled={refreshing}
              >
                <RefreshCw size={13} strokeWidth={1.75} />
                <span>{refreshing ? 'Đang làm mới...' : 'Làm mới'}</span>
              </button>
            </div>
          </div>

          {error && (
            <div className="alert alert-danger">
              <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
              <div>{error}</div>
            </div>
          )}

          {loading ? (
            <div className="skeleton-block">
              <SkeletonRoomGrid count={6} />
            </div>
          ) : !error && activeTab === 'rooms' && (
            filteredRooms.length === 0 ? (
              <div className="alert alert-warning">
                <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
                <div>
                  Không tìm thấy phòng phù hợp với bộ lọc hiện tại.
                  <button
                    type="button"
                    onClick={handleResetFilters}
                    style={{
                      background: 'none',
                      border: 'none',
                      color: '#FFFFFF',
                      textDecoration: 'underline',
                      cursor: 'pointer',
                      marginLeft: 6,
                      fontFamily: 'inherit',
                      fontSize: 'inherit',
                    }}
                  >
                    Xem tất cả phòng
                  </button>
                </div>
              </div>
            ) : (
              <>
                <div className="legend-bar">
                  <span className="legend-item"><span className="status-dot dot-trong"></span> Trống</span>
                  <span className="legend-item"><span className="status-dot dot-dang-hat"></span> Đang hát</span>
                  <span className="legend-item"><span className="status-dot dot-dang-don"></span> Đang dọn</span>
                  <span className="legend-item"><span className="status-dot dot-bao-tri"></span> Bảo trì</span>
                </div>
                <div className="room-workspace">
                  <div className="room-tile-grid room-tile-grid--3">
                    {filteredRooms.map((r) => (
                      <button
                        key={r.maPhong}
                        type="button"
                        className={`room-tile ${r.maPhong === activeRoom?.maPhong ? 'selected' : ''}`}
                        onClick={() => setSelectedRoom(r.maPhong)}
                      >
                        <div className="room-tile-top">
                          <span className="room-tile-code">{r.maPhong}</span>
                          <span className={`status-dot ${DOT_BY_STATUS[r.trangThai] || 'dot-bao-tri'}`}></span>
                        </div>
                        <div className="room-tile-name">{r.tenPhong}</div>
                        <div><StatusBadge status={r.trangThai} /></div>
                        <div className="room-tile-meta">
                          <span>{r.tenLoaiPhong} • {r.sucChua} ng</span>
                          <span>{fmtGiaGio(r.giaTheoGio)}</span>
                        </div>
                      </button>
                    ))}
                  </div>
                  {activeRoom && (
                    <div className="room-detail-panel">
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14, gap: 10 }}>
                        <div className="card-title">{activeRoom.maPhong} — {activeRoom.tenPhong}</div>
                        <StatusBadge status={activeRoom.trangThai} />
                      </div>
                      <div className="detail-kv">
                        <span className="text-muted">Loại phòng</span><strong>{activeRoom.tenLoaiPhong}</strong>
                      </div>
                      <div className="detail-kv">
                        <span className="text-muted">Sức chứa tối đa</span><strong>{activeRoom.sucChua} người</strong>
                      </div>
                      <div className="detail-kv">
                        <span className="text-muted">Giá giờ tiêu chuẩn</span><strong>{fmtMoney(activeRoom.giaTheoGio)} / giờ</strong>
                      </div>
                      <div className="detail-kv">
                        <span className="text-muted">Chính sách tính giờ</span><strong>Làm tròn theo mốc 15 phút</strong>
                      </div>
                      <div style={{ marginTop: 18 }}>
                        {activeRoom.trangThai === 'Bảo trì' ? (
                          <button type="button" className="btn btn-outline btn-pill" style={{ width: '100%' }} disabled>
                            Phòng đang bảo trì
                          </button>
                        ) : (
                          <Link
                            to={`/khach-dat-phong?type=${encodeURIComponent(activeRoom.tenLoaiPhong || '')}`}
                            className="btn btn-primary btn-pill"
                            style={{ width: '100%' }}
                          >
                            <CalendarDays size={15} strokeWidth={1.75} />
                            <span>Đặt phòng loại {activeRoom.tenLoaiPhong}</span>
                          </Link>
                        )}
                      </div>
                    </div>
                  )}
                </div>
              </>
            )
          )}

          {!loading && !error && activeTab === 'prices' && (
            filteredPrices.length === 0 ? (
              <div className="alert alert-warning">
                <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
                <div>Không tìm thấy bảng giá phù hợp với từ khóa <strong>"{kw}"</strong>.</div>
              </div>
            ) : (
              <>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Loại phòng</th>
                        <th>Sức chứa</th>
                        <th className="text-right">Giờ thường (00h–17h)</th>
                        <th className="text-right">Giờ cao điểm (17h–24h)</th>
                        <th className="text-right">Cuối tuần / Lễ</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredPrices.map((p) => (
                        <tr key={p.maLoaiPhong}>
                          <td className="fw-bold">{p.tenLoaiPhong}</td>
                          <td>{p.moTaSucChua}</td>
                          <td className="text-right">{fmtMoney(p.gioThuong)}</td>
                          <td className="text-right fw-bold" style={{ color: 'var(--accent-text)' }}>{fmtMoney(p.gioCaoDiem)}</td>
                          <td className="text-right fw-bold">{fmtMoney(p.cuoiTuan)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
                <p className="text-muted" style={{ marginTop: 14, fontSize: 13.5 }}>
                  * Thành viên hạng Bạc được giảm 5%, hạng Vàng giảm 10% trên tổng hóa đơn và cộng điểm tích lũy sau mỗi lần thanh toán.
                </p>
              </>
            )
          )}

          {!loading && !error && activeTab === 'menu' && (
            filteredServices.length === 0 ? (
              <div className="alert alert-warning">
                <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
                <div>Không tìm thấy món phù hợp với từ khóa <strong>"{kw}"</strong>.</div>
              </div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Mã</th>
                      <th>Tên món / thức uống</th>
                      <th>Nhóm</th>
                      <th className="text-right">Đơn giá</th>
                      <th>Tình trạng</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredServices.map((s) => (
                      <tr key={s.maDichVu}>
                        <td className="fw-bold">{s.maDichVu}</td>
                        <td className="fw-bold">{s.tenDichVu}</td>
                        <td><span className="badge badge-purple">{s.tenNhomDV}</span></td>
                        <td className="text-right fw-bold">{fmtMoney(s.donGiaBan)}</td>
                        <td>
                          {s.conHang ? (
                            <span className="badge badge-success">Sẵn sàng phục vụ</span>
                          ) : (
                            <span className="badge badge-danger">Tạm hết hàng</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}
        </section>
      </div>
    </CustomerLayout>
  )
}
